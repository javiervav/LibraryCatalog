package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.FavoriteModel
import com.javiervav.librarycatalog.domain.model.aBookDetailModel
import com.javiervav.librarycatalog.domain.model.aFavoriteModel
import com.javiervav.librarycatalog.domain.repository.FakeFavoritesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesUseCasesTest {
    private val repository = FakeFavoritesRepository()

    @Test
    fun `ObserveFavorites emits the list on every change`() = runTest {
        val useCase = ObserveFavoritesUseCase(repository)
        val emissions = mutableListOf<List<FavoriteModel>>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) { useCase().toList(emissions) }

        val first = aFavoriteModel(id = BookId("1"))
        val second = aFavoriteModel(id = BookId("2"))
        repository.favorites.value = listOf(first)
        repository.favorites.value = listOf(second, first)
        job.cancel()

        assertEquals(listOf(emptyList(), listOf(first), listOf(second, first)), emissions)
    }

    @Test
    fun `ObserveIsFavorite emits true only while the id is a favorite`() = runTest {
        val useCase = ObserveIsFavoriteUseCase(repository)
        val emissions = mutableListOf<Boolean>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) { useCase(BookId("1")).toList(emissions) }

        repository.favorites.value = listOf(aFavoriteModel(id = BookId("2")))
        repository.favorites.value = listOf(aFavoriteModel(id = BookId("1")))
        repository.favorites.value = emptyList()
        job.cancel()

        // The fake maps a StateFlow, so repeated equal values are emitted: compare the distinct run.
        val distinctRun = emissions.filterIndexed { i, v -> i == 0 || emissions[i - 1] != v }
        assertEquals(listOf(false, true, false), distinctRun)
        assertEquals(false, useCase(BookId("1")).first())
    }

    @Test
    fun `AddFavorite forwards the loaded detail`() = runTest {
        val detail = aBookDetailModel(id = BookId("42"))

        AddFavoriteUseCase(repository)(detail)

        assertEquals(listOf(detail), repository.addCalls)
    }

    @Test
    fun `RemoveFavorite forwards the id`() = runTest {
        RemoveFavoriteUseCase(repository)(BookId("42"))

        assertEquals(listOf(BookId("42")), repository.removeCalls)
    }

    @Test
    fun `CheckFavoriteAvailability forwards the id and returns the result`() = runTest {
        val useCase = CheckFavoriteAvailabilityUseCase(repository)
        repository.checkAvailabilityResult = Outcome.Success(false)

        assertEquals(Outcome.Success(false), useCase(BookId("42")))
        assertEquals(listOf(BookId("42")), repository.checkAvailabilityCalls)
    }

    @Test
    fun `CheckFavoriteAvailability propagates every failure`() = runTest {
        val useCase = CheckFavoriteAvailabilityUseCase(repository)
        listOf(CatalogError.Network, CatalogError.Source, CatalogError.NotFound).forEach { error ->
            repository.checkAvailabilityResult = Outcome.Failure(error)
            assertEquals(Outcome.Failure(error), useCase(BookId("1")))
        }
    }

    @Test
    fun `ReorderFavorites forwards the ids in order and records the call`() = runTest {
        val ids = listOf(BookId("3"), BookId("1"), BookId("2"))

        ReorderFavoritesUseCase(repository)(ids)

        assertEquals(listOf(ids), repository.reorderCalls)
    }

    @Test
    fun `fake reorder applies the rule with missing on top and unknown ignored and repeated counted once`() = runTest {
        val a = aFavoriteModel(id = BookId("a"))
        val b = aFavoriteModel(id = BookId("b"))
        val c = aFavoriteModel(id = BookId("c"))
        val d = aFavoriteModel(id = BookId("d"))
        repository.favorites.value = listOf(a, b, c, d)

        // a and c are missing: they stay on top in their current order.
        repository.reorderFavorites(listOf(BookId("d"), BookId("zz"), BookId("b"), BookId("d")))

        assertEquals(listOf(a, c, d, b), repository.favorites.value)
    }
}
