package com.javiervav.librarycatalog.presentation.comicnews

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.ComicNewsError
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.ComicNewsPageModel
import com.javiervav.librarycatalog.domain.model.ComicNewsStatusModel
import com.javiervav.librarycatalog.domain.model.aComicNewsBookModel
import com.javiervav.librarycatalog.domain.repository.ComicNewsRepository
import com.javiervav.librarycatalog.domain.repository.FakeComicNewsRepository
import com.javiervav.librarycatalog.domain.usecase.GetComicNewsPageUseCase
import com.javiervav.librarycatalog.domain.usecase.MarkComicNewsSeenUseCase
import com.javiervav.librarycatalog.domain.usecase.ObserveComicNewsStatusUseCase
import com.javiervav.librarycatalog.presentation.MainDispatcherRule
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import org.junit.Rule

class ComicNewsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class Call(val page: Int) {
        val result = CompletableDeferred<Outcome<ComicNewsPageModel, ComicNewsError>>()
    }

    /** The shared fake, with page calls that stay suspended until the test completes them. */
    private class ControlledRepository(
        val fake: FakeComicNewsRepository = FakeComicNewsRepository(),
    ) : ComicNewsRepository by fake {
        val calls = mutableListOf<Call>()

        /** While set and not completed, markAllSeen stays suspended. */
        var markGate: CompletableDeferred<Unit>? = null

        override suspend fun getPage(page: Int): Outcome<ComicNewsPageModel, ComicNewsError> {
            val call = Call(page)
            calls += call
            return call.result.await()
        }

        override suspend fun markAllSeen() {
            markGate?.await()
            fake.markAllSeen()
        }
    }

    private val repository = ControlledRepository()
    private val viewModel by lazy { newViewModel() }

    private fun newViewModel() = ComicNewsViewModel(
        ObserveComicNewsStatusUseCase(repository),
        GetComicNewsPageUseCase(repository),
        MarkComicNewsSeenUseCase(repository),
    )

    private val marks get() = repository.fake.markAllSeenCalls

    private fun page(vararg ids: String, hasMore: Boolean = false) = Outcome.Success(
        ComicNewsPageModel(
            books = ids.map { aComicNewsBookModel(id = BookId(it)) },
            hasMore = hasMore,
        ),
    )

    private fun complete(outcome: Outcome<ComicNewsPageModel, ComicNewsError>) {
        repository.calls.last().result.complete(outcome)
    }

    private fun loadFirstPage(hasMore: Boolean = true) {
        viewModel
        complete(page("1", "2", hasMore = hasMore))
    }

    private fun books() = assertIs<ComicNewsContentUIState.Books>(viewModel.state.value.content)

    private fun ids() = books().books.map { it.id }

    @Test
    fun `creation requests page 0 and stays Loading without marking`() {
        assertEquals(ComicNewsContentUIState.Loading, viewModel.state.value.content)
        assertEquals(listOf(0), repository.calls.map { it.page })
        assertEquals(0, marks)
    }

    @Test
    fun `the header follows the saved status`() {
        viewModel
        repository.fake.status.value =
            ComicNewsStatusModel(hasUnseen = true, newCount = 2, totalCount = 83)

        assertEquals(ComicNewsHeaderUIModel(totalCount = 83, newCount = 2), viewModel.state.value.header)
    }

    @Test
    fun `a loaded first page is shown and marked as seen`() {
        loadFirstPage()

        assertEquals(listOf("1", "2"), ids())
        assertEquals(1, marks)
    }

    @Test
    fun `an empty list is shown and marked as seen`() {
        viewModel
        complete(page())

        assertEquals(ComicNewsContentUIState.Empty, viewModel.state.value.content)
        assertEquals(1, marks)
    }

    @Test
    fun `a failed first page is shown and not marked`() {
        viewModel
        complete(Outcome.Failure(ComicNewsError.Network))
        viewModel.onEvent(ComicNewsUIEvent.Shown)

        assertEquals(
            ComicNewsContentUIState.Error(ErrorUIModel.NoConnection),
            viewModel.state.value.content,
        )
        assertEquals(0, marks)
    }

    @Test
    fun `a removed list is shown and Retry does nothing`() {
        viewModel
        complete(Outcome.Failure(ComicNewsError.ListUnavailable))
        viewModel.onEvent(ComicNewsUIEvent.Retry)
        viewModel.onEvent(ComicNewsUIEvent.Shown)

        assertEquals(ComicNewsContentUIState.ListUnavailable, viewModel.state.value.content)
        assertEquals(1, repository.calls.size)
        assertEquals(0, marks)
    }

    @Test
    fun `Retry asks for page 0 again, only once while loading`() {
        viewModel
        complete(Outcome.Failure(ComicNewsError.Source))

        viewModel.onEvent(ComicNewsUIEvent.Retry)
        viewModel.onEvent(ComicNewsUIEvent.Retry)

        assertEquals(ComicNewsContentUIState.Loading, viewModel.state.value.content)
        assertEquals(listOf(0, 0), repository.calls.map { it.page })

        complete(page("1"))

        assertEquals(listOf("1"), ids())
        assertEquals(1, marks)
    }

    @Test
    fun `Shown marks as seen only once the list is loaded`() {
        viewModel.onEvent(ComicNewsUIEvent.Shown)
        assertEquals(0, marks)

        complete(page("1"))
        viewModel.onEvent(ComicNewsUIEvent.Shown)

        assertEquals(2, marks)
    }

    @Test
    fun `Shown marks an empty list as seen`() {
        viewModel
        complete(page())

        viewModel.onEvent(ComicNewsUIEvent.Shown)

        assertEquals(2, marks)
    }

    @Test
    fun `LoadNextPage appends the next page and marks it as seen`() {
        loadFirstPage()

        viewModel.onEvent(ComicNewsUIEvent.LoadNextPage)
        assertEquals(NextPageUIState.Loading, books().nextPage)
        assertEquals(1, marks)
        complete(page("3", hasMore = true))

        assertEquals(listOf("1", "2", "3"), ids())
        assertEquals(2, marks)

        viewModel.onEvent(ComicNewsUIEvent.LoadNextPage)
        assertEquals(listOf(0, 1, 2), repository.calls.map { it.page })
    }

    @Test
    fun `LoadNextPage is ignored while loading or without more pages`() {
        viewModel.onEvent(ComicNewsUIEvent.LoadNextPage)
        assertEquals(1, repository.calls.size)

        complete(page("1", hasMore = true))
        viewModel.onEvent(ComicNewsUIEvent.LoadNextPage)
        viewModel.onEvent(ComicNewsUIEvent.LoadNextPage)
        assertEquals(2, repository.calls.size)

        complete(page("2"))
        viewModel.onEvent(ComicNewsUIEvent.LoadNextPage)
        assertEquals(2, repository.calls.size)
    }

    @Test
    fun `a failed next page keeps the books and only RetryNextPage asks again`() {
        loadFirstPage()
        viewModel.onEvent(ComicNewsUIEvent.LoadNextPage)
        complete(Outcome.Failure(ComicNewsError.ListUnavailable))

        assertEquals(NextPageUIState.Failed, books().nextPage)
        assertEquals(listOf("1", "2"), ids())
        assertEquals(1, marks)
        viewModel.onEvent(ComicNewsUIEvent.LoadNextPage)
        assertEquals(2, repository.calls.size)

        viewModel.onEvent(ComicNewsUIEvent.RetryNextPage)
        viewModel.onEvent(ComicNewsUIEvent.RetryNextPage)
        assertEquals(listOf(0, 1, 1), repository.calls.map { it.page })
        complete(page("3"))

        assertEquals(listOf("1", "2", "3"), ids())
        assertEquals(2, marks)
    }

    @Test
    fun `RetryNextPage does nothing without a failure`() {
        loadFirstPage()

        viewModel.onEvent(ComicNewsUIEvent.RetryNextPage)

        assertEquals(1, repository.calls.size)
    }

    @Test
    fun `marking as seen finishes even if the ViewModel is cleared`() {
        val store = ViewModelStore()
        val gate = CompletableDeferred<Unit>()
        repository.markGate = gate
        ViewModelProvider.create(store, viewModelFactory { initializer { newViewModel() } })[
            ComicNewsViewModel::class,
        ]
        complete(page("1"))

        store.clear()
        assertEquals(0, marks)
        assertTrue(gate.complete(Unit))

        assertEquals(1, marks)
    }
}
