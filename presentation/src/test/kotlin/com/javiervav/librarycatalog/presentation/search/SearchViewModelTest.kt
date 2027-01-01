package com.javiervav.librarycatalog.presentation.search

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
import com.javiervav.librarycatalog.domain.model.aBookSummaryModel
import com.javiervav.librarycatalog.domain.repository.CatalogRepository
import com.javiervav.librarycatalog.domain.usecase.SearchBooksUseCase
import com.javiervav.librarycatalog.presentation.MainDispatcherRule
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.CompletableDeferred
import org.junit.Rule

class SearchViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class Call(val query: String, val page: Int) {
        val result = CompletableDeferred<Outcome<SearchPageModel, CatalogError>>()
    }

    /** Repository whose calls stay suspended until the test completes them. */
    private class ControlledRepository : CatalogRepository {
        val calls = mutableListOf<Call>()

        override suspend fun searchBooks(query: String, page: Int): Outcome<SearchPageModel, CatalogError> {
            val call = Call(query, page)
            calls += call
            return call.result.await()
        }

        override suspend fun getBooksByAuthor(
            authorId: AuthorId,
            order: BookOrderModel,
            page: Int,
        ): Outcome<SearchPageModel, CatalogError> = error("Not used by the search tests")

        override suspend fun getComicsByTheme(
            theme: ComicThemeModel,
            filter: ComicFilterModel,
            order: BookOrderModel,
            page: Int,
        ): Outcome<SearchPageModel, CatalogError> = error("Not used by the search tests")

        override suspend fun getChildrenBooks(
            list: ChildrenListModel,
            filter: ChildrenFilterModel,
            order: BookOrderModel,
            page: Int,
        ): Outcome<SearchPageModel, CatalogError> = error("Not used by the search tests")

        override suspend fun getBookDetail(id: BookId): Outcome<BookDetailModel, CatalogError> =
            error("Not used by the search tests")
    }

    private val repository = ControlledRepository()
    private val viewModel = SearchViewModel(SearchBooksUseCase(repository))

    private fun page(vararg ids: String, hasMore: Boolean = false, total: Int? = 10) =
        Outcome.Success(
            SearchPageModel(
                books = ids.map { aBookSummaryModel(id = BookId(it)) },
                hasMore = hasMore,
                totalCount = total,
            ),
        )

    private fun searchWithResults(hasMore: Boolean = true) {
        viewModel.onEvent(SearchUIEvent.Search("dune"))
        repository.calls.last().result.complete(page("1", "2", hasMore = hasMore))
    }

    private fun results() = assertIs<SearchUIState.Results>(viewModel.state.value)

    @Test
    fun `initial state is Initial`() {
        assertEquals(SearchUIState.Initial, viewModel.state.value)
    }

    @Test
    fun `search with a blank text does nothing`() {
        viewModel.onEvent(SearchUIEvent.Search("   "))

        assertEquals(SearchUIState.Initial, viewModel.state.value)
        assertEquals(0, repository.calls.size)
    }

    @Test
    fun `search trims the text, shows Loading and requests page 0`() {
        viewModel.onEvent(SearchUIEvent.Search("  dune "))

        assertEquals(SearchUIState.Loading("dune"), viewModel.state.value)
        assertEquals("dune", repository.calls.single().query)
        assertEquals(0, repository.calls.single().page)
    }

    @Test
    fun `search with books ends in Results`() {
        searchWithResults()

        val state = results()
        assertEquals("dune", state.query)
        assertEquals(2, state.books.size)
        assertEquals(0, state.lastLoadedPage)
    }

    @Test
    fun `search without books ends in Empty`() {
        viewModel.onEvent(SearchUIEvent.Search("dune"))
        repository.calls.last().result.complete(page())

        assertEquals(SearchUIState.Empty("dune"), viewModel.state.value)
    }

    @Test
    fun `search failure ends in Error`() {
        viewModel.onEvent(SearchUIEvent.Search("dune"))
        repository.calls.last().result.complete(Outcome.Failure(CatalogError.Network))

        assertEquals(SearchUIState.Error("dune", ErrorUIModel.NoConnection), viewModel.state.value)
    }

    @Test
    fun `Retry repeats the failed query`() {
        viewModel.onEvent(SearchUIEvent.Search("dune"))
        repository.calls.last().result.complete(Outcome.Failure(CatalogError.Network))

        viewModel.onEvent(SearchUIEvent.Retry)

        assertEquals(SearchUIState.Loading("dune"), viewModel.state.value)
        assertEquals(2, repository.calls.size)
        assertEquals("dune", repository.calls.last().query)
        assertEquals(0, repository.calls.last().page)
    }

    @Test
    fun `a second failure after Retry shows the new error and can be retried again`() {
        viewModel.onEvent(SearchUIEvent.Search("dune"))
        repository.calls.last().result.complete(Outcome.Failure(CatalogError.Network))
        viewModel.onEvent(SearchUIEvent.Retry)
        repository.calls.last().result.complete(Outcome.Failure(CatalogError.Source))

        assertEquals(
            SearchUIState.Error("dune", ErrorUIModel.ServiceUnavailable),
            viewModel.state.value,
        )

        viewModel.onEvent(SearchUIEvent.Retry)

        assertEquals(SearchUIState.Loading("dune"), viewModel.state.value)
        assertEquals(3, repository.calls.size)
    }

    @Test
    fun `Retry outside Error does nothing`() {
        searchWithResults()

        viewModel.onEvent(SearchUIEvent.Retry)

        assertEquals(1, repository.calls.size)
    }

    @Test
    fun `LoadNextPage requests the next page and appends it`() {
        searchWithResults()

        viewModel.onEvent(SearchUIEvent.LoadNextPage)

        assertEquals(NextPageUIState.Loading, results().nextPage)
        assertEquals("dune", repository.calls.last().query)
        assertEquals(1, repository.calls.last().page)

        repository.calls.last().result.complete(page("3", hasMore = false))

        val state = results()
        assertEquals(listOf("1", "2", "3"), state.books.map { it.id })
        assertEquals(1, state.lastLoadedPage)
        assertEquals(false, state.hasMore)
        assertEquals(NextPageUIState.Idle, state.nextPage)
    }

    @Test
    fun `LoadNextPage does nothing without more pages`() {
        searchWithResults(hasMore = false)

        viewModel.onEvent(SearchUIEvent.LoadNextPage)

        assertEquals(1, repository.calls.size)
    }

    @Test
    fun `LoadNextPage does nothing while a page is loading`() {
        searchWithResults()
        viewModel.onEvent(SearchUIEvent.LoadNextPage)

        viewModel.onEvent(SearchUIEvent.LoadNextPage)

        assertEquals(2, repository.calls.size)
    }

    @Test
    fun `LoadNextPage does nothing outside Results`() {
        viewModel.onEvent(SearchUIEvent.LoadNextPage)

        assertEquals(0, repository.calls.size)
    }

    @Test
    fun `LoadNextPage does nothing after a failed page`() {
        searchWithResults()
        viewModel.onEvent(SearchUIEvent.LoadNextPage)
        repository.calls.last().result.complete(Outcome.Failure(CatalogError.Source))

        viewModel.onEvent(SearchUIEvent.LoadNextPage)

        assertEquals(2, repository.calls.size)
    }

    @Test
    fun `next page failure keeps the books and RetryNextPage requests the same page`() {
        searchWithResults()
        viewModel.onEvent(SearchUIEvent.LoadNextPage)
        repository.calls.last().result.complete(Outcome.Failure(CatalogError.Network))

        assertEquals(NextPageUIState.Failed, results().nextPage)
        assertEquals(2, results().books.size)

        viewModel.onEvent(SearchUIEvent.RetryNextPage)

        assertEquals(NextPageUIState.Loading, results().nextPage)
        assertEquals(3, repository.calls.size)
        assertEquals(1, repository.calls.last().page)

        repository.calls.last().result.complete(page("3"))

        assertEquals(3, results().books.size)
        assertEquals(NextPageUIState.Idle, results().nextPage)
    }

    @Test
    fun `a second next page failure keeps the books and can be retried again`() {
        searchWithResults()
        viewModel.onEvent(SearchUIEvent.LoadNextPage)
        repository.calls.last().result.complete(Outcome.Failure(CatalogError.Network))
        viewModel.onEvent(SearchUIEvent.RetryNextPage)
        repository.calls.last().result.complete(Outcome.Failure(CatalogError.Source))

        assertEquals(NextPageUIState.Failed, results().nextPage)
        assertEquals(2, results().books.size)

        viewModel.onEvent(SearchUIEvent.RetryNextPage)

        assertEquals(listOf(0, 1, 1, 1), repository.calls.map { it.page })
    }

    @Test
    fun `RetryNextPage does nothing unless the next page failed`() {
        searchWithResults()

        viewModel.onEvent(SearchUIEvent.RetryNextPage)

        assertEquals(1, repository.calls.size)
    }

    @Test
    fun `a new search cancels the previous search`() {
        viewModel.onEvent(SearchUIEvent.Search("dune"))
        val first = repository.calls.last()

        viewModel.onEvent(SearchUIEvent.Search("emma"))
        val second = repository.calls.last()
        first.result.complete(page("1"))

        assertEquals(SearchUIState.Loading("emma"), viewModel.state.value)

        second.result.complete(page("2"))

        assertEquals("emma", results().query)
        assertEquals(listOf("2"), results().books.map { it.id })
    }

    @Test
    fun `a new search cancels a page load in progress`() {
        searchWithResults()
        viewModel.onEvent(SearchUIEvent.LoadNextPage)
        val nextPage = repository.calls.last()

        viewModel.onEvent(SearchUIEvent.Search("emma"))
        val second = repository.calls.last()
        nextPage.result.complete(page("3"))

        assertEquals(SearchUIState.Loading("emma"), viewModel.state.value)

        second.result.complete(page("9", hasMore = false))

        assertEquals(listOf("9"), results().books.map { it.id })
        assertEquals(0, results().lastLoadedPage)
    }

    @Test
    fun `ClearSearch with results goes back to Initial without new requests`() {
        searchWithResults()

        viewModel.onEvent(SearchUIEvent.ClearSearch)

        assertEquals(SearchUIState.Initial, viewModel.state.value)
        assertEquals(1, repository.calls.size)
    }

    @Test
    fun `ClearSearch cancels a first page load in progress`() {
        viewModel.onEvent(SearchUIEvent.Search("dune"))
        val first = repository.calls.last()

        viewModel.onEvent(SearchUIEvent.ClearSearch)
        first.result.complete(page("1"))

        assertEquals(SearchUIState.Initial, viewModel.state.value)
    }

    @Test
    fun `ClearSearch cancels a next page load in progress`() {
        searchWithResults()
        viewModel.onEvent(SearchUIEvent.LoadNextPage)
        val nextPage = repository.calls.last()

        viewModel.onEvent(SearchUIEvent.ClearSearch)
        nextPage.result.complete(page("3"))

        assertEquals(SearchUIState.Initial, viewModel.state.value)
    }

    @Test
    fun `after ClearSearch paging and Retry do nothing and a new search works`() {
        searchWithResults()
        viewModel.onEvent(SearchUIEvent.ClearSearch)

        viewModel.onEvent(SearchUIEvent.LoadNextPage)
        viewModel.onEvent(SearchUIEvent.Retry)

        assertEquals(SearchUIState.Initial, viewModel.state.value)
        assertEquals(1, repository.calls.size)

        viewModel.onEvent(SearchUIEvent.Search("emma"))
        repository.calls.last().result.complete(page("9"))

        assertEquals("emma", results().query)
        assertEquals(listOf("9"), results().books.map { it.id })
    }
}
