package com.javiervav.librarycatalog.presentation.detail

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.BookOrderModel
import com.javiervav.librarycatalog.domain.model.ChildrenFilterModel
import com.javiervav.librarycatalog.domain.model.ChildrenListModel
import com.javiervav.librarycatalog.domain.model.ComicFilterModel
import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.model.aBookDetailModel
import com.javiervav.librarycatalog.domain.model.aFavoriteModel
import com.javiervav.librarycatalog.domain.repository.CatalogRepository
import com.javiervav.librarycatalog.domain.repository.FakeFavoritesRepository
import com.javiervav.librarycatalog.domain.repository.FavoritesRepository
import com.javiervav.librarycatalog.domain.usecase.AddFavoriteUseCase
import com.javiervav.librarycatalog.domain.usecase.GetBookDetailUseCase
import com.javiervav.librarycatalog.domain.usecase.ObserveIsFavoriteUseCase
import com.javiervav.librarycatalog.domain.usecase.RemoveFavoriteUseCase
import com.javiervav.librarycatalog.presentation.MainDispatcherRule
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Before
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class DetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class Call(val id: BookId) {
        val result = CompletableDeferred<Outcome<BookDetailModel, CatalogError>>()
    }

    /** Repository whose calls stay suspended until the test completes them. */
    private class ControlledRepository : CatalogRepository {
        val calls = mutableListOf<Call>()

        override suspend fun searchBooks(query: String, page: Int): Outcome<SearchPageModel, CatalogError> =
            error("Not used by the detail tests")

        override suspend fun getBooksByAuthor(
            authorId: AuthorId,
            order: BookOrderModel,
            page: Int,
        ): Outcome<SearchPageModel, CatalogError> = error("Not used by the detail tests")

        override suspend fun getComicsByTheme(
            theme: ComicThemeModel,
            filter: ComicFilterModel,
            order: BookOrderModel,
            page: Int,
        ): Outcome<SearchPageModel, CatalogError> = error("Not used by the detail tests")

        override suspend fun getChildrenBooks(
            list: ChildrenListModel,
            filter: ChildrenFilterModel,
            order: BookOrderModel,
            page: Int,
        ): Outcome<SearchPageModel, CatalogError> = error("Not used by the detail tests")

        override suspend fun getBookDetail(id: BookId): Outcome<BookDetailModel, CatalogError> {
            val call = Call(id)
            calls += call
            return call.result.await()
        }
    }

    private val repository = ControlledRepository()

    private val favorites = FakeFavoritesRepository()
    private lateinit var viewModel: DetailViewModel

    private fun createViewModel(favoritesRepository: FavoritesRepository) = DetailViewModel(
        bookId = BookId("42"),
        getBookDetail = GetBookDetailUseCase(repository),
        observeIsFavorite = ObserveIsFavoriteUseCase(favoritesRepository),
        addFavorite = AddFavoriteUseCase(favoritesRepository),
        removeFavorite = RemoveFavoriteUseCase(favoritesRepository),
    )

    private fun setFavorite(value: Boolean) {
        favorites.favorites.value = if (value) listOf(aFavoriteModel(id = BookId("42"))) else emptyList()
    }

    private fun loadSuccess(book: BookDetailModel = aBookDetailModel(id = BookId("42"))) {
        repository.calls.last().result.complete(Outcome.Success(book))
    }

    // Not a property initializer: loading on creation needs the Main dispatcher set by the rule.
    @Before
    fun setUp() {
        viewModel = createViewModel(favorites)
    }

    @Test
    fun `loads the detail of the given book on creation`() {
        assertEquals(DetailUIState(isFavorite = false), viewModel.state.value)
        assertEquals(BookId("42"), repository.calls.single().id)
    }

    @Test
    fun `success shows the content`() {
        repository.calls.single().result.complete(Outcome.Success(aBookDetailModel(title = "Dune")))

        assertEquals("Dune", assertIs<DetailLoadUIState.Content>(viewModel.state.value.load).book.title)
    }

    @Test
    fun `network failure shows the no connection error`() {
        repository.calls.single().result.complete(Outcome.Failure(CatalogError.Network))

        assertEquals(DetailLoadUIState.Error(ErrorUIModel.NoConnection), viewModel.state.value.load)
    }

    @Test
    fun `source failure shows the service unavailable error`() {
        repository.calls.single().result.complete(Outcome.Failure(CatalogError.Source))

        assertEquals(DetailLoadUIState.Error(ErrorUIModel.ServiceUnavailable), viewModel.state.value.load)
    }

    @Test
    fun `Retry after an error shows Loading and loads again`() {
        repository.calls.single().result.complete(Outcome.Failure(CatalogError.Network))

        viewModel.onEvent(DetailUIEvent.Retry)

        assertEquals(DetailUIState(isFavorite = false), viewModel.state.value)
        assertEquals(2, repository.calls.size)
        assertEquals(BookId("42"), repository.calls.last().id)

        repository.calls.last().result.complete(Outcome.Success(aBookDetailModel(title = "Dune")))
        assertIs<DetailLoadUIState.Content>(viewModel.state.value.load)
    }

    @Test
    fun `a second failure after Retry shows the new error and can be retried again`() {
        repository.calls.last().result.complete(Outcome.Failure(CatalogError.Network))
        viewModel.onEvent(DetailUIEvent.Retry)
        repository.calls.last().result.complete(Outcome.Failure(CatalogError.Source))

        assertEquals(
            DetailLoadUIState.Error(ErrorUIModel.ServiceUnavailable),
            viewModel.state.value.load,
        )

        viewModel.onEvent(DetailUIEvent.Retry)

        assertEquals(DetailLoadUIState.Loading, viewModel.state.value.load)
        assertEquals(3, repository.calls.size)
    }

    @Test
    fun `Failed NotFound shows the NotFound state and Retry is ignored`() {
        repository.calls.single().result.complete(Outcome.Failure(CatalogError.NotFound))
        assertEquals(DetailLoadUIState.NotFound, viewModel.state.value.load)

        viewModel.onEvent(DetailUIEvent.Retry)

        assertEquals(1, repository.calls.size)
        assertEquals(DetailLoadUIState.NotFound, viewModel.state.value.load)
    }

    @Test
    fun `observes isFavorite from the start, while loading`() {
        assertEquals(DetailLoadUIState.Loading, viewModel.state.value.load)
        assertEquals(false, viewModel.state.value.isFavorite)

        setFavorite(true)

        assertEquals(DetailLoadUIState.Loading, viewModel.state.value.load)
        assertEquals(true, viewModel.state.value.isFavorite)
    }

    @Test
    fun `observes isFavorite with NotFound`() {
        repository.calls.single().result.complete(Outcome.Failure(CatalogError.NotFound))
        setFavorite(true)
        assertEquals(DetailLoadUIState.NotFound, viewModel.state.value.load)
        assertEquals(true, viewModel.state.value.isFavorite)

        setFavorite(false)
        assertEquals(false, viewModel.state.value.isFavorite)
    }

    @Test
    fun `AddFavorite on Content that is not a favorite adds the loaded detail without a new request`() {
        val book = aBookDetailModel(id = BookId("42"), title = "Dune")
        loadSuccess(book)

        viewModel.onEvent(DetailUIEvent.AddFavorite)

        assertEquals(listOf(book), favorites.addCalls)
        assertEquals(1, repository.calls.size)
        // No optimistic state: nothing changes until the flow emits.
        assertEquals(false, viewModel.state.value.isFavorite)

        setFavorite(true)
        assertEquals(true, viewModel.state.value.isFavorite)
    }

    @Test
    fun `AddFavorite is ignored while loading, on error and on NotFound`() {
        viewModel.onEvent(DetailUIEvent.AddFavorite)

        repository.calls.single().result.complete(Outcome.Failure(CatalogError.Network))
        viewModel.onEvent(DetailUIEvent.AddFavorite)

        viewModel.onEvent(DetailUIEvent.Retry)
        repository.calls.last().result.complete(Outcome.Failure(CatalogError.NotFound))
        viewModel.onEvent(DetailUIEvent.AddFavorite)

        assertTrue(favorites.addCalls.isEmpty())
    }

    @Test
    fun `AddFavorite is ignored when the book is already a favorite`() {
        setFavorite(true)
        loadSuccess()

        viewModel.onEvent(DetailUIEvent.AddFavorite)

        assertTrue(favorites.addCalls.isEmpty())
    }

    @Test
    fun `AddFavorite is ignored until isFavorite has a value`() {
        // A repository whose flow has not emitted: isFavorite stays null.
        val silent = object : FavoritesRepository by favorites {
            override fun observeIsFavorite(id: BookId) = emptyFlow<Boolean>()
        }
        val silentViewModel = createViewModel(silent)
        loadSuccess()
        assertEquals(null, silentViewModel.state.value.isFavorite)

        silentViewModel.onEvent(DetailUIEvent.AddFavorite)

        assertTrue(favorites.addCalls.isEmpty())
    }

    @Test
    fun `AddFavorite after a Retry uses the detail of the new load`() {
        repository.calls.single().result.complete(Outcome.Failure(CatalogError.Network))
        viewModel.onEvent(DetailUIEvent.Retry)
        val book = aBookDetailModel(id = BookId("42"), title = "Second load")
        loadSuccess(book)

        viewModel.onEvent(DetailUIEvent.AddFavorite)

        assertEquals(listOf(book), favorites.addCalls)
    }

    @Test
    fun `RemoveFavorite on Content of a favorite removes it`() {
        loadSuccess()
        setFavorite(true)

        viewModel.onEvent(DetailUIEvent.RemoveFavorite)

        assertEquals(listOf(BookId("42")), favorites.removeCalls)
        // No optimistic state: still a favorite until the flow emits.
        assertEquals(true, viewModel.state.value.isFavorite)

        setFavorite(false)
        assertEquals(false, viewModel.state.value.isFavorite)
    }

    @Test
    fun `RemoveFavorite on NotFound of a favorite removes it and the screen stays NotFound`() {
        repository.calls.single().result.complete(Outcome.Failure(CatalogError.NotFound))
        setFavorite(true)

        viewModel.onEvent(DetailUIEvent.RemoveFavorite)
        assertEquals(listOf(BookId("42")), favorites.removeCalls)

        setFavorite(false)
        assertEquals(DetailLoadUIState.NotFound, viewModel.state.value.load)
        assertEquals(false, viewModel.state.value.isFavorite)
    }

    @Test
    fun `RemoveFavorite is ignored while loading even if it is a favorite`() {
        setFavorite(true)

        viewModel.onEvent(DetailUIEvent.RemoveFavorite)

        assertTrue(favorites.removeCalls.isEmpty())
    }

    @Test
    fun `RemoveFavorite on a network error removes it and the screen stays in the error`() {
        assertRemovesOnError(CatalogError.Network, ErrorUIModel.NoConnection)
    }

    @Test
    fun `RemoveFavorite on a source error removes it and the screen stays in the error`() {
        assertRemovesOnError(CatalogError.Source, ErrorUIModel.ServiceUnavailable)
    }

    private fun assertRemovesOnError(error: CatalogError, shown: ErrorUIModel) {
        repository.calls.single().result.complete(Outcome.Failure(error))
        setFavorite(true)

        viewModel.onEvent(DetailUIEvent.RemoveFavorite)
        assertEquals(listOf(BookId("42")), favorites.removeCalls)

        setFavorite(false)
        viewModel.onEvent(DetailUIEvent.AddFavorite)

        assertEquals(DetailUIState(DetailLoadUIState.Error(shown), isFavorite = false), viewModel.state.value)
        assertTrue(favorites.addCalls.isEmpty())
        assertEquals(1, repository.calls.size)
    }

    @Test
    fun `RemoveFavorite is ignored when the book is not a favorite`() {
        loadSuccess()
        viewModel.onEvent(DetailUIEvent.RemoveFavorite)
        assertTrue(favorites.removeCalls.isEmpty())
    }

    @Test
    fun `Retry outside Error does nothing`() {
        viewModel.onEvent(DetailUIEvent.Retry)
        assertEquals(1, repository.calls.size)

        repository.calls.single().result.complete(Outcome.Success(aBookDetailModel()))
        val content = viewModel.state.value
        viewModel.onEvent(DetailUIEvent.Retry)

        assertEquals(1, repository.calls.size)
        assertEquals(content, viewModel.state.value)
    }
}
