package com.javiervav.librarycatalog.presentation.detail

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.model.aBookDetailModel
import com.javiervav.librarycatalog.domain.repository.CatalogRepository
import com.javiervav.librarycatalog.domain.usecase.GetBookDetailUseCase
import com.javiervav.librarycatalog.presentation.MainDispatcherRule
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import kotlinx.coroutines.CompletableDeferred
import org.junit.Before
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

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

        override suspend fun getBookDetail(id: BookId): Outcome<BookDetailModel, CatalogError> {
            val call = Call(id)
            calls += call
            return call.result.await()
        }
    }

    private val repository = ControlledRepository()

    // Created per test, after the rule has set Dispatchers.Main: the load starts on creation.
    private val viewModel by lazy { DetailViewModel(BookId("42"), GetBookDetailUseCase(repository)) }

    @Before
    fun createViewModel() {
        viewModel
    }

    @Test
    fun `loads the detail of the given book on creation`() {
        assertEquals(DetailUIState.Loading, viewModel.state.value)
        assertEquals(BookId("42"), repository.calls.single().id)
    }

    @Test
    fun `success shows the content`() {
        repository.calls.single().result.complete(Outcome.Success(aBookDetailModel(title = "Dune")))

        assertEquals("Dune", assertIs<DetailUIState.Content>(viewModel.state.value).book.title)
    }

    @Test
    fun `network failure shows the no connection error`() {
        repository.calls.single().result.complete(Outcome.Failure(CatalogError.Network))

        assertEquals(DetailUIState.Error(ErrorUIModel.NoConnection), viewModel.state.value)
    }

    @Test
    fun `source failure shows the service unavailable error`() {
        repository.calls.single().result.complete(Outcome.Failure(CatalogError.Source))

        assertEquals(DetailUIState.Error(ErrorUIModel.ServiceUnavailable), viewModel.state.value)
    }

    @Test
    fun `Retry after an error shows Loading and loads again`() {
        repository.calls.single().result.complete(Outcome.Failure(CatalogError.Network))

        viewModel.onEvent(DetailUIEvent.Retry)

        assertEquals(DetailUIState.Loading, viewModel.state.value)
        assertEquals(2, repository.calls.size)
        assertEquals(BookId("42"), repository.calls.last().id)

        repository.calls.last().result.complete(Outcome.Success(aBookDetailModel(title = "Dune")))
        assertIs<DetailUIState.Content>(viewModel.state.value)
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
