package com.javiervav.librarycatalog.presentation.booklist

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.BookOrderModel
import com.javiervav.librarycatalog.domain.model.ComicFilterModel
import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.model.aBookSummaryModel
import com.javiervav.librarycatalog.domain.repository.CatalogRepository
import com.javiervav.librarycatalog.domain.usecase.GetBooksByAuthorUseCase
import com.javiervav.librarycatalog.domain.usecase.GetComicsByThemeUseCase
import com.javiervav.librarycatalog.presentation.MainDispatcherRule
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.CompletableDeferred
import org.junit.Before
import org.junit.Rule

class BookListViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    /** [source] tells which of the two operations of the repository was called. */
    private data class Request(val source: BookListSource, val order: BookOrderModel, val page: Int)

    /** Repository whose calls stay suspended until the test completes them. */
    private class ControlledRepository : CatalogRepository {
        val requests = mutableListOf<Request>()
        val filters = mutableListOf<ComicFilterModel>()
        private val results =
            mutableListOf<CompletableDeferred<Outcome<SearchPageModel, CatalogError>>>()

        fun complete(
            outcome: Outcome<SearchPageModel, CatalogError>,
            request: Int = results.lastIndex,
        ) {
            results[request].complete(outcome)
        }

        private suspend fun suspendRequest(
            request: Request,
        ): Outcome<SearchPageModel, CatalogError> {
            requests += request
            val result = CompletableDeferred<Outcome<SearchPageModel, CatalogError>>()
            results += result
            return result.await()
        }

        override suspend fun getBooksByAuthor(
            authorId: AuthorId,
            order: BookOrderModel,
            page: Int,
        ): Outcome<SearchPageModel, CatalogError> =
            suspendRequest(Request(BookListSource.Author(authorId), order, page))

        override suspend fun searchBooks(
            query: String,
            page: Int,
        ): Outcome<SearchPageModel, CatalogError> = error("Not used by the book list tests")

        override suspend fun getComicsByTheme(
            theme: ComicThemeModel,
            filter: ComicFilterModel,
            order: BookOrderModel,
            page: Int,
        ): Outcome<SearchPageModel, CatalogError> {
            filters += filter
            return suspendRequest(Request(BookListSource.Theme(theme), order, page))
        }

        override suspend fun getBookDetail(id: BookId): Outcome<BookDetailModel, CatalogError> =
            error("Not used by the book list tests")
    }

    private val authorId = AuthorId("109788")
    private lateinit var repository: ControlledRepository
    private lateinit var viewModel: BookListViewModel

    /** A new list of [source] over an empty repository. */
    private fun open(source: BookListSource) {
        repository = ControlledRepository()
        viewModel = BookListViewModel(
            source,
            GetBooksByAuthorUseCase(repository),
            GetComicsByThemeUseCase(repository),
        )
    }

    // Not a property initializer: it loads on creation and needs the Main dispatcher set by the
    // rule. The tests of a theme open their own list.
    @Before
    fun openAuthor() = open(BookListSource.Author(authorId))

    private fun request(page: Int, order: BookOrderModel = BookOrderModel.NEWEST_FIRST) =
        Request(BookListSource.Author(authorId), order, page)

    private fun oldest(page: Int) = request(page, BookOrderModel.OLDEST_FIRST)

    private val theme = BookListSource.Theme(ComicThemeModel.HORROR)

    private fun themeRequest(page: Int, order: BookOrderModel = BookOrderModel.MOST_POPULAR) =
        Request(theme, order, page)

    private fun change(order: BookOrderUIModel) =
        viewModel.onEvent(BookListUIEvent.ChangeOrder(order))

    private fun page(vararg ids: String, hasMore: Boolean = false) =
        Outcome.Success(
            SearchPageModel(
                books = ids.map { aBookSummaryModel(id = BookId(it)) },
                hasMore = hasMore,
                totalCount = null,
            ),
        )

    private fun books() = assertIs<BookListUIState.Books>(viewModel.state.value)

    @Test
    fun `creation shows Loading and requests page 0 once`() {
        assertEquals(BookListUIState.Loading(BookOrderUIModel.NEWEST_FIRST), viewModel.state.value)
        assertEquals(listOf(request(0)), repository.requests)
    }

    @Test
    fun `events while the first page loads do nothing`() {
        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        viewModel.onEvent(BookListUIEvent.RetryNextPage)
        viewModel.onEvent(BookListUIEvent.Retry)

        assertEquals(listOf(request(0)), repository.requests)
    }

    @Test
    fun `first page failure ends in Error and Retry requests page 0 again`() {
        repository.complete(Outcome.Failure(CatalogError.Network))
        assertEquals(
            BookListUIState.Error(ErrorUIModel.NoConnection, BookOrderUIModel.NEWEST_FIRST, null),
            viewModel.state.value,
        )

        viewModel.onEvent(BookListUIEvent.Retry)

        assertEquals(BookListUIState.Loading(BookOrderUIModel.NEWEST_FIRST), viewModel.state.value)
        assertEquals(listOf(request(0), request(0)), repository.requests)
        repository.complete(page("1"))
        assertEquals(listOf("1"), books().books.map { it.id })
    }

    @Test
    fun `LoadNextPage requests the following pages one at a time`() {
        repository.complete(page("1", hasMore = true))

        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        assertEquals(NextPageUIState.Loading, books().nextPage)
        repository.complete(page("2", hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        repository.complete(page("3"))

        assertEquals(listOf(request(0), request(1), request(2)), repository.requests)
        assertEquals(listOf("1", "2", "3"), books().books.map { it.id })
    }

    @Test
    fun `an empty page with more pages lets the next one be requested`() {
        repository.complete(page(hasMore = true))

        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        repository.complete(page(hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)

        assertEquals(listOf(request(0), request(1), request(2)), repository.requests)
    }

    @Test
    fun `LoadNextPage does nothing at the end of the list`() {
        repository.complete(page("1"))

        viewModel.onEvent(BookListUIEvent.LoadNextPage)

        assertEquals(listOf(request(0)), repository.requests)
    }

    @Test
    fun `after a next page failure only RetryNextPage requests it again`() {
        repository.complete(page("1", hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        repository.complete(Outcome.Failure(CatalogError.Source))

        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        assertEquals(NextPageUIState.Failed, books().nextPage)
        assertEquals(2, repository.requests.size)

        viewModel.onEvent(BookListUIEvent.RetryNextPage)

        assertEquals(listOf(request(0), request(1), request(1)), repository.requests)
        repository.complete(page("2"))
        assertEquals(listOf("1", "2"), books().books.map { it.id })
    }

    @Test
    fun `retrying a next page keeps the oldest first order`() {
        repository.complete(page("1", "2"))
        change(BookOrderUIModel.OLDEST_FIRST)
        repository.complete(page("2", hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        repository.complete(Outcome.Failure(CatalogError.Network))

        viewModel.onEvent(BookListUIEvent.RetryNextPage)
        repository.complete(page("1"))

        assertEquals(listOf(request(0), oldest(0), oldest(1), oldest(1)), repository.requests)
        assertEquals(listOf("2", "1"), books().books.map { it.id })
    }

    @Test
    fun `RetryNextPage and Retry do nothing without a failure`() {
        repository.complete(page("1", hasMore = true))

        viewModel.onEvent(BookListUIEvent.RetryNextPage)
        viewModel.onEvent(BookListUIEvent.Retry)

        assertEquals(listOf(request(0)), repository.requests)
    }

    @Test
    fun `choosing the active order requests nothing`() {
        repository.complete(page("1", "2"))

        change(BookOrderUIModel.NEWEST_FIRST)

        assertEquals(listOf(request(0)), repository.requests)
    }

    @Test
    fun `order cannot change during the first load nor after its failure`() {
        change(BookOrderUIModel.OLDEST_FIRST)
        repository.complete(Outcome.Failure(CatalogError.Network))
        change(BookOrderUIModel.OLDEST_FIRST)

        assertEquals(listOf(request(0)), repository.requests)
    }

    @Test
    fun `another order requests page 0 and the following pages keep it`() {
        repository.complete(page("1", "2"))

        change(BookOrderUIModel.OLDEST_FIRST)
        repository.complete(page("2", hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        repository.complete(page("1"))

        assertEquals(listOf(request(0), oldest(0), oldest(1)), repository.requests)
        assertEquals(listOf("2", "1"), books().books.map { it.id })
    }

    @Test
    fun `changing the order discards a next page in progress`() {
        repository.complete(page("1", hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)

        change(BookOrderUIModel.OLDEST_FIRST)
        repository.complete(page("9"), request = 1)
        repository.complete(page("3"))

        assertEquals(listOf("3"), books().books.map { it.id })
    }

    @Test
    fun `changing the order again discards the previous reorder`() {
        repository.complete(page("1", "2"))
        change(BookOrderUIModel.OLDEST_FIRST)

        change(BookOrderUIModel.NEWEST_FIRST)
        repository.complete(page("9"), request = 1)
        assertIs<BookListUIState.Loading>(viewModel.state.value)
        repository.complete(page("3"))

        assertEquals(listOf(request(0), oldest(0), request(0)), repository.requests)
        assertEquals(listOf("3"), books().books.map { it.id })
    }

    @Test
    fun `after a failed reorder, retry repeats the order and the other one can be chosen`() {
        repository.complete(page("1", "2"))
        change(BookOrderUIModel.OLDEST_FIRST)
        repository.complete(Outcome.Failure(CatalogError.Source))

        viewModel.onEvent(BookListUIEvent.Retry)
        repository.complete(Outcome.Failure(CatalogError.Source))
        change(BookOrderUIModel.NEWEST_FIRST)

        assertEquals(listOf(request(0), oldest(0), oldest(0), request(0)), repository.requests)
    }

    @Test
    fun `a theme starts loading and requests page 0 by popularity`() {
        open(theme)

        assertEquals(BookListUIState.Loading(BookOrderUIModel.MOST_POPULAR), viewModel.state.value)
        assertEquals(listOf(themeRequest(0)), repository.requests)
    }

    @Test
    fun `a theme is requested without filters, on every page`() {
        open(theme)
        repository.complete(page("1", hasMore = true))

        viewModel.onEvent(BookListUIEvent.LoadNextPage)

        assertEquals(listOf(ComicFilterModel(), ComicFilterModel()), repository.filters)
    }

    @Test
    fun `the following pages of a theme are requested by popularity`() {
        open(theme)
        repository.complete(page("1", hasMore = true))

        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        repository.complete(page("2"))

        assertEquals(listOf(themeRequest(0), themeRequest(1)), repository.requests)
        assertEquals(listOf("1", "2"), books().books.map { it.id })
    }

    @Test
    fun `a theme requests page 0 in another order and its following pages keep it`() {
        open(theme)
        repository.complete(page("1", "2"))

        change(BookOrderUIModel.NEWEST_FIRST)
        repository.complete(page("2", hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        repository.complete(page("1"))
        change(BookOrderUIModel.OLDEST_FIRST)
        repository.complete(page("1", "2"))
        change(BookOrderUIModel.MOST_POPULAR)

        assertEquals(
            listOf(
                themeRequest(0),
                themeRequest(0, BookOrderModel.NEWEST_FIRST),
                themeRequest(1, BookOrderModel.NEWEST_FIRST),
                themeRequest(0, BookOrderModel.OLDEST_FIRST),
                themeRequest(0),
            ),
            repository.requests,
        )
    }

    @Test
    fun `retries of a theme ask for the theme again`() {
        open(theme)
        repository.complete(Outcome.Failure(CatalogError.Network))
        viewModel.onEvent(BookListUIEvent.Retry)
        repository.complete(page("1", hasMore = true))
        viewModel.onEvent(BookListUIEvent.LoadNextPage)
        repository.complete(Outcome.Failure(CatalogError.Source))

        viewModel.onEvent(BookListUIEvent.RetryNextPage)

        assertEquals(
            listOf(themeRequest(0), themeRequest(0), themeRequest(1), themeRequest(1)),
            repository.requests,
        )
    }
}
