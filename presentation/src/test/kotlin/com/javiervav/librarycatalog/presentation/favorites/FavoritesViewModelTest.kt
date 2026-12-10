package com.javiervav.librarycatalog.presentation.favorites

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.FavoriteModel
import com.javiervav.librarycatalog.domain.model.ShelfMarkModel
import com.javiervav.librarycatalog.domain.model.aFavoriteModel
import com.javiervav.librarycatalog.domain.repository.FakeFavoritesRepository
import com.javiervav.librarycatalog.domain.repository.FavoritesRepository
import com.javiervav.librarycatalog.domain.usecase.CheckFavoriteAvailabilityUseCase
import com.javiervav.librarycatalog.domain.usecase.ObserveFavoritesUseCase
import com.javiervav.librarycatalog.domain.usecase.RemoveFavoriteUseCase
import com.javiervav.librarycatalog.domain.usecase.ReorderFavoritesUseCase
import com.javiervav.librarycatalog.presentation.MainDispatcherRule
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class FavoritesViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    /** Repository whose availability checks stay suspended until the test completes them. */
    private class ControlledRepository : FavoritesRepository by FakeFavoritesRepository() {
        val fake = FakeFavoritesRepository()
        val pending = mutableMapOf<BookId, CompletableDeferred<Outcome<Boolean, CatalogError>>>()
        val checkCalls = mutableListOf<BookId>()

        override fun observeFavorites() = fake.observeFavorites()

        override suspend fun removeFavorite(id: BookId) = fake.removeFavorite(id)

        /** When false, a reorder is only recorded and the list does not emit (database not yet updated). */
        var reorderEmits = true
        val reorderCalls = mutableListOf<List<BookId>>()

        override suspend fun reorderFavorites(orderedIds: List<BookId>) {
            reorderCalls += orderedIds
            if (reorderEmits) fake.reorderFavorites(orderedIds)
        }

        override suspend fun checkAvailability(id: BookId): Outcome<Boolean, CatalogError> {
            checkCalls += id
            val deferred = CompletableDeferred<Outcome<Boolean, CatalogError>>()
            pending[id] = deferred
            return deferred.await()
        }
    }

    private val repository = ControlledRepository()

    private fun viewModel() = FavoritesViewModel(
        ObserveFavoritesUseCase(repository),
        CheckFavoriteAvailabilityUseCase(repository),
        RemoveFavoriteUseCase(repository),
        ReorderFavoritesUseCase(repository),
    )

    private val one = aFavoriteModel(id = BookId("1"), title = "One")
    private val two = aFavoriteModel(id = BookId("2"), title = "Two")

    private fun FavoritesViewModel.checkOf(id: String) =
        assertIs<FavoritesUIState.Content>(state.value).favorites.single { it.id == id }.check

    @Test
    fun `starts in Loading before the first emission`() {
        // A Flow that has not emitted yet: use a fresh repository whose list never emits.
        val neverEmits = object : FavoritesRepository by FakeFavoritesRepository() {
            override fun observeFavorites() = emptyFlow<List<FavoriteModel>>()
        }
        val viewModel = FavoritesViewModel(
            ObserveFavoritesUseCase(neverEmits),
            CheckFavoriteAvailabilityUseCase(neverEmits),
            RemoveFavoriteUseCase(neverEmits),
            ReorderFavoritesUseCase(neverEmits),
        )

        assertEquals(FavoritesUIState.Loading, viewModel.state.value)
    }

    @Test
    fun `empty emission shows Empty`() {
        assertEquals(FavoritesUIState.Empty, viewModel().state.value)
    }

    @Test
    fun `emission with data shows Content and makes no availability request`() {
        repository.fake.favorites.value = listOf(one, two)

        val viewModel = viewModel()

        val content = assertIs<FavoritesUIState.Content>(viewModel.state.value)
        assertEquals(listOf("1", "2"), content.favorites.map { it.id })
        assertTrue(repository.checkCalls.isEmpty())
        assertTrue(repository.fake.checkAvailabilityCalls.isEmpty())
    }

    @Test
    fun `check shows Checking and then the result`() {
        repository.fake.favorites.value = listOf(one)
        val viewModel = viewModel()

        viewModel.onEvent(FavoritesUIEvent.CheckAvailability("1"))
        assertEquals(AvailabilityCheckUIModel.Checking, viewModel.checkOf("1"))

        repository.pending.getValue(BookId("1")).complete(Outcome.Success(true))
        assertEquals(AvailabilityCheckUIModel.Available, viewModel.checkOf("1"))
    }

    @Test
    fun `check on a multiple-block card does not call the use case`() {
        repository.fake.favorites.value = listOf(
            aFavoriteModel(
                id = BookId("1"),
                shelfMarks = listOf(ShelfMarkModel("A", "Sala 1"), ShelfMarkModel("B", "Sala 2")),
            ),
        )
        val viewModel = viewModel()
        val before = viewModel.state.value
        assertIs<FavoriteCopiesUIModel.MultipleBlocks>(
            assertIs<FavoritesUIState.Content>(before).favorites.single().copies,
        )

        viewModel.onEvent(FavoritesUIEvent.CheckAvailability("1"))

        assertTrue(repository.checkCalls.isEmpty())
        assertEquals(before, viewModel.state.value)
    }

    @Test
    fun `second tap while Checking is ignored`() {
        repository.fake.favorites.value = listOf(one)
        val viewModel = viewModel()

        viewModel.onEvent(FavoritesUIEvent.CheckAvailability("1"))
        viewModel.onEvent(FavoritesUIEvent.CheckAvailability("1"))

        assertEquals(listOf(BookId("1")), repository.checkCalls)
    }

    @Test
    fun `two cards can be checked at the same time`() {
        repository.fake.favorites.value = listOf(one, two)
        val viewModel = viewModel()

        viewModel.onEvent(FavoritesUIEvent.CheckAvailability("1"))
        viewModel.onEvent(FavoritesUIEvent.CheckAvailability("2"))
        assertEquals(AvailabilityCheckUIModel.Checking, viewModel.checkOf("1"))
        assertEquals(AvailabilityCheckUIModel.Checking, viewModel.checkOf("2"))

        repository.pending.getValue(BookId("2")).complete(Outcome.Success(false))
        assertEquals(AvailabilityCheckUIModel.Checking, viewModel.checkOf("1"))
        assertEquals(AvailabilityCheckUIModel.Unavailable, viewModel.checkOf("2"))
    }

    @Test
    fun `NotFound gives NotInCatalog and no new check`() {
        repository.fake.favorites.value = listOf(one)
        val viewModel = viewModel()

        viewModel.onEvent(FavoritesUIEvent.CheckAvailability("1"))
        repository.pending.getValue(BookId("1")).complete(Outcome.Failure(CatalogError.NotFound))
        assertEquals(AvailabilityCheckUIModel.NotInCatalog, viewModel.checkOf("1"))

        viewModel.onEvent(FavoritesUIEvent.CheckAvailability("1"))

        assertEquals(1, repository.checkCalls.size)
        assertEquals(AvailabilityCheckUIModel.NotInCatalog, viewModel.checkOf("1"))
    }

    @Test
    fun `failed check can be retried`() {
        repository.fake.favorites.value = listOf(one)
        val viewModel = viewModel()

        viewModel.onEvent(FavoritesUIEvent.CheckAvailability("1"))
        repository.pending.getValue(BookId("1")).complete(Outcome.Failure(CatalogError.Network))
        assertEquals(
            AvailabilityCheckUIModel.Failed(ErrorUIModel.NoConnection),
            viewModel.checkOf("1"),
        )

        viewModel.onEvent(FavoritesUIEvent.CheckAvailability("1"))
        assertEquals(AvailabilityCheckUIModel.Checking, viewModel.checkOf("1"))
        assertEquals(2, repository.checkCalls.size)
    }

    @Test
    fun `check of an absent id is ignored`() {
        repository.fake.favorites.value = listOf(one)
        val viewModel = viewModel()

        viewModel.onEvent(FavoritesUIEvent.CheckAvailability("9"))

        assertTrue(repository.checkCalls.isEmpty())
    }

    @Test
    fun `remove calls the use case and the card disappears when the list emits`() {
        repository.fake.favorites.value = listOf(one, two)
        val viewModel = viewModel()

        viewModel.onEvent(FavoritesUIEvent.Remove("1"))
        assertEquals(listOf(BookId("1")), repository.fake.removeCalls)
        assertEquals(2, assertIs<FavoritesUIState.Content>(viewModel.state.value).favorites.size)

        repository.fake.favorites.value = listOf(two)
        assertEquals(
            listOf("2"),
            assertIs<FavoritesUIState.Content>(viewModel.state.value).favorites.map { it.id },
        )
    }

    @Test
    fun `remove of an absent id is ignored`() {
        repository.fake.favorites.value = listOf(one)
        val viewModel = viewModel()

        viewModel.onEvent(FavoritesUIEvent.Remove("9"))

        assertTrue(repository.fake.removeCalls.isEmpty())
    }

    @Test
    fun `removing during a check does not bring the card back`() {
        repository.fake.favorites.value = listOf(one, two)
        val viewModel = viewModel()
        viewModel.onEvent(FavoritesUIEvent.CheckAvailability("1"))

        viewModel.onEvent(FavoritesUIEvent.Remove("1"))
        repository.fake.favorites.value = listOf(two)
        repository.pending.getValue(BookId("1")).complete(Outcome.Success(true))

        assertEquals(
            listOf("2"),
            assertIs<FavoritesUIState.Content>(viewModel.state.value).favorites.map { it.id },
        )
    }

    @Test
    fun `a new emission keeps the result of the checked card`() {
        repository.fake.favorites.value = listOf(one, two)
        val viewModel = viewModel()
        viewModel.onEvent(FavoritesUIEvent.CheckAvailability("1"))
        repository.pending.getValue(BookId("1")).complete(Outcome.Success(true))

        repository.fake.favorites.value = listOf(one.copy(title = "One v2"), two)

        assertEquals(AvailabilityCheckUIModel.Available, viewModel.checkOf("1"))
    }

    @Test
    fun `a check in flight when the card becomes multiple-block is ignored when it finishes`() {
        repository.fake.favorites.value = listOf(one)
        val viewModel = viewModel()
        viewModel.onEvent(FavoritesUIEvent.CheckAvailability("1"))
        assertEquals(AvailabilityCheckUIModel.Checking, viewModel.checkOf("1"))

        repository.fake.favorites.value = listOf(
            one.copy(shelfMarks = listOf(ShelfMarkModel("A", "Sala 1"), ShelfMarkModel("B", "Sala 2"))),
        )
        val afterEmission = viewModel.state.value
        assertIs<FavoriteCopiesUIModel.MultipleBlocks>(
            assertIs<FavoritesUIState.Content>(afterEmission).favorites.single().copies,
        )

        repository.pending.getValue(BookId("1")).complete(Outcome.Success(true))

        assertEquals(afterEmission, viewModel.state.value)
        assertEquals(listOf(BookId("1")), repository.checkCalls)
    }

    private fun FavoritesViewModel.ids() =
        assertIs<FavoritesUIState.Content>(state.value).favorites.map { it.id }

    @Test
    fun `reorder calls the use case with the ids in order and does not change the state by itself`() {
        repository.fake.favorites.value = listOf(one, two)
        val viewModel = viewModel()
        val before = viewModel.state.value
        repository.reorderEmits = false

        viewModel.onEvent(FavoritesUIEvent.Reorder(listOf("2", "1")))

        assertEquals(listOf(listOf(BookId("2"), BookId("1"))), repository.reorderCalls)
        assertEquals(before, viewModel.state.value)
    }

    @Test
    fun `state changes when the list emits the new order and the checks follow their id`() {
        repository.fake.favorites.value = listOf(one, two)
        val viewModel = viewModel()
        viewModel.onEvent(FavoritesUIEvent.CheckAvailability("1"))
        viewModel.onEvent(FavoritesUIEvent.CheckAvailability("2"))
        repository.pending.getValue(BookId("2")).complete(Outcome.Success(true))

        viewModel.onEvent(FavoritesUIEvent.Reorder(listOf("2", "1")))

        assertEquals(listOf("2", "1"), viewModel.ids())
        assertEquals(AvailabilityCheckUIModel.Available, viewModel.checkOf("2"))
        assertEquals(AvailabilityCheckUIModel.Checking, viewModel.checkOf("1"))

        repository.pending.getValue(BookId("1")).complete(Outcome.Success(false))
        assertEquals(AvailabilityCheckUIModel.Unavailable, viewModel.checkOf("1"))
        assertEquals(AvailabilityCheckUIModel.Available, viewModel.checkOf("2"))
    }

    @Test
    fun `reorder with the same order is ignored`() {
        repository.fake.favorites.value = listOf(one, two)
        val viewModel = viewModel()

        viewModel.onEvent(FavoritesUIEvent.Reorder(listOf("1", "2")))

        assertTrue(repository.reorderCalls.isEmpty())
    }

    @Test
    fun `reorder is ignored in Loading`() {
        val neverEmits = FakeFavoritesRepository()
        val loading = object : FavoritesRepository by neverEmits {
            override fun observeFavorites() = emptyFlow<List<FavoriteModel>>()
        }
        val viewModel = FavoritesViewModel(
            ObserveFavoritesUseCase(loading),
            CheckFavoriteAvailabilityUseCase(loading),
            RemoveFavoriteUseCase(loading),
            ReorderFavoritesUseCase(loading),
        )

        viewModel.onEvent(FavoritesUIEvent.Reorder(listOf("2", "1")))

        assertEquals(FavoritesUIState.Loading, viewModel.state.value)
        assertTrue(neverEmits.reorderCalls.isEmpty())
    }

    @Test
    fun `reorder is ignored in Empty`() {
        val viewModel = viewModel()

        viewModel.onEvent(FavoritesUIEvent.Reorder(listOf("2", "1")))

        assertEquals(FavoritesUIState.Empty, viewModel.state.value)
        assertTrue(repository.reorderCalls.isEmpty())
    }
}
