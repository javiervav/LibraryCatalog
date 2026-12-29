package com.javiervav.librarycatalog.presentation.authorbooks

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.model.aBookSummaryModel
import com.javiervav.librarycatalog.domain.repository.CatalogRepository
import com.javiervav.librarycatalog.domain.usecase.GetBooksByAuthorUseCase
import com.javiervav.librarycatalog.presentation.MainDispatcherRule
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.CompletableDeferred
import org.junit.Before
import org.junit.Rule

class AuthorBooksViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private data class Request(val authorId: AuthorId, val excluded: BookId, val page: Int)

    /** Repository whose calls stay suspended until the test completes them. */
    private class ControlledRepository : CatalogRepository {
        val requests = mutableListOf<Request>()
        private val results = mutableListOf<CompletableDeferred<Outcome<SearchPageModel, CatalogError>>>()

        fun complete(outcome: Outcome<SearchPageModel, CatalogError>) {
            results.last().complete(outcome)
        }

        override suspend fun getBooksByAuthor(
            authorId: AuthorId,
            excluded: BookId,
            page: Int,
        ): Outcome<SearchPageModel, CatalogError> {
            requests += Request(authorId, excluded, page)
            val result = CompletableDeferred<Outcome<SearchPageModel, CatalogError>>()
            results += result
            return result.await()
        }

        override suspend fun searchBooks(query: String, page: Int): Outcome<SearchPageModel, CatalogError> =
            error("Not used by the author books tests")

        override suspend fun getBookDetail(id: BookId): Outcome<BookDetailModel, CatalogError> =
            error("Not used by the author books tests")
    }

    private val authorId = AuthorId("109788")
    private val source = BookId("7")
    private val repository = ControlledRepository()
    private lateinit var viewModel: AuthorBooksViewModel

    // Not a property initializer: it loads on creation and needs the Main dispatcher set by the rule.
    @Before
    fun createViewModel() {
        viewModel = AuthorBooksViewModel(authorId, source, GetBooksByAuthorUseCase(repository))
    }

    private fun request(page: Int) = Request(authorId, source, page)

    private fun page(vararg ids: String, hasMore: Boolean = false) =
        Outcome.Success(
            SearchPageModel(
                books = ids.map { aBookSummaryModel(id = BookId(it)) },
                hasMore = hasMore,
                totalCount = null,
            ),
        )

    private fun books() = assertIs<AuthorBooksUIState.Books>(viewModel.state.value)

    @Test
    fun `creation shows Loading and requests page 0 once`() {
        assertEquals(AuthorBooksUIState.Loading, viewModel.state.value)
        assertEquals(listOf(request(0)), repository.requests)
    }

    @Test
    fun `events while the first page loads do nothing`() {
        viewModel.onEvent(AuthorBooksUIEvent.LoadNextPage)
        viewModel.onEvent(AuthorBooksUIEvent.RetryNextPage)
        viewModel.onEvent(AuthorBooksUIEvent.Retry)

        assertEquals(listOf(request(0)), repository.requests)
    }

    @Test
    fun `first page failure ends in Error and Retry requests page 0 again`() {
        repository.complete(Outcome.Failure(CatalogError.Network))
        assertEquals(AuthorBooksUIState.Error(ErrorUIModel.NoConnection), viewModel.state.value)

        viewModel.onEvent(AuthorBooksUIEvent.Retry)

        assertEquals(AuthorBooksUIState.Loading, viewModel.state.value)
        assertEquals(listOf(request(0), request(0)), repository.requests)
        repository.complete(page("1"))
        assertEquals(listOf("1"), books().books.map { it.id })
    }

    @Test
    fun `LoadNextPage requests the following pages one at a time`() {
        repository.complete(page("1", hasMore = true))

        viewModel.onEvent(AuthorBooksUIEvent.LoadNextPage)
        viewModel.onEvent(AuthorBooksUIEvent.LoadNextPage)
        assertEquals(NextPageUIState.Loading, books().nextPage)
        repository.complete(page("2", hasMore = true))
        viewModel.onEvent(AuthorBooksUIEvent.LoadNextPage)
        repository.complete(page("3"))

        assertEquals(listOf(request(0), request(1), request(2)), repository.requests)
        assertEquals(listOf("1", "2", "3"), books().books.map { it.id })
    }

    @Test
    fun `an empty page with more pages lets the next one be requested`() {
        repository.complete(page(hasMore = true))

        viewModel.onEvent(AuthorBooksUIEvent.LoadNextPage)
        repository.complete(page(hasMore = true))
        viewModel.onEvent(AuthorBooksUIEvent.LoadNextPage)

        assertEquals(listOf(request(0), request(1), request(2)), repository.requests)
    }

    @Test
    fun `LoadNextPage does nothing at the end of the list`() {
        repository.complete(page("1"))

        viewModel.onEvent(AuthorBooksUIEvent.LoadNextPage)

        assertEquals(listOf(request(0)), repository.requests)
    }

    @Test
    fun `after a next page failure only RetryNextPage requests it again`() {
        repository.complete(page("1", hasMore = true))
        viewModel.onEvent(AuthorBooksUIEvent.LoadNextPage)
        repository.complete(Outcome.Failure(CatalogError.Source))

        viewModel.onEvent(AuthorBooksUIEvent.LoadNextPage)
        assertEquals(NextPageUIState.Failed, books().nextPage)
        assertEquals(2, repository.requests.size)

        viewModel.onEvent(AuthorBooksUIEvent.RetryNextPage)

        assertEquals(listOf(request(0), request(1), request(1)), repository.requests)
        repository.complete(page("2"))
        assertEquals(listOf("1", "2"), books().books.map { it.id })
    }

    @Test
    fun `RetryNextPage and Retry do nothing without a failure`() {
        repository.complete(page("1", hasMore = true))

        viewModel.onEvent(AuthorBooksUIEvent.RetryNextPage)
        viewModel.onEvent(AuthorBooksUIEvent.Retry)

        assertEquals(listOf(request(0)), repository.requests)
    }
}
