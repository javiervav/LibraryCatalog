package com.javiervav.librarycatalog.presentation.booklist

import androidx.lifecycle.viewModelScope
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookOrderModel
import com.javiervav.librarycatalog.domain.model.ComicFilterModel
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.usecase.GetBooksByAuthorUseCase
import com.javiervav.librarycatalog.domain.usecase.GetComicsByThemeUseCase
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import com.javiervav.librarycatalog.presentation.mvi.MviViewModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = BookListViewModel.Factory::class)
class BookListViewModel @AssistedInject constructor(
    @Assisted private val source: BookListSource,
    private val getBooksByAuthor: GetBooksByAuthorUseCase,
    private val getComicsByTheme: GetComicsByThemeUseCase,
) : MviViewModel<BookListUIState, BookListUIEvent, BookListMutation>(
    BookListUIState.Loading(order = source.orders.first()),
    ::reduce,
) {

    /** The only job of the list: first page or any later page. */
    private var loadJob: Job? = null

    init {
        // The initial state is already Loading: no LoadStarted needed on creation.
        loadFirstPage()
    }

    override fun onEvent(event: BookListUIEvent) {
        when (event) {
            is BookListUIEvent.ChangeOrder -> changeOrder(event.order)
            BookListUIEvent.LoadNextPage -> loadNextPage()
            BookListUIEvent.RetryNextPage -> {
                if ((state.value as? BookListUIState.Books)?.nextPage == NextPageUIState.Failed) {
                    loadNextPage(allowFailed = true)
                }
            }
            BookListUIEvent.Retry -> {
                if (state.value is BookListUIState.Error) {
                    mutate(BookListMutation.LoadStarted)
                    loadFirstPage()
                }
            }
        }
    }

    /** Ignored for the active order and where there is no order control. */
    private fun changeOrder(order: BookOrderUIModel) {
        val current = state.value
        val hasControl = when (current) {
            is BookListUIState.Books -> true
            is BookListUIState.Loading -> current.reorder != null
            is BookListUIState.Error -> current.reorder != null
            is BookListUIState.Empty -> false
        }
        if (!hasControl || current.order == order) return
        loadJob?.cancel()
        mutate(BookListMutation.OrderChanged(order.toModel()))
        loadFirstPage()
    }

    private fun loadFirstPage() {
        loadJob?.cancel()
        val order = state.value.order.toModel()
        loadJob = viewModelScope.launch {
            when (val outcome = requestPage(order, page = 0)) {
                is Outcome.Success -> mutate(BookListMutation.FirstPageLoaded(outcome.value))
                is Outcome.Failure -> mutate(BookListMutation.FirstPageFailed(outcome.error))
            }
        }
    }

    private fun loadNextPage(allowFailed: Boolean = false) {
        val current = state.value as? BookListUIState.Books ?: return
        val allowed = current.nextPage == NextPageUIState.Idle ||
            (allowFailed && current.nextPage == NextPageUIState.Failed)
        if (!current.hasMore || !allowed) return
        mutate(BookListMutation.NextPageStarted)
        loadJob = viewModelScope.launch {
            when (val outcome = requestPage(current.order.toModel(), current.lastLoadedPage + 1)) {
                is Outcome.Success -> mutate(BookListMutation.NextPageLoaded(outcome.value))
                is Outcome.Failure -> mutate(BookListMutation.NextPageFailed)
            }
        }
    }

    /** One page of the books of [source], for the first page and the following ones. */
    private suspend fun requestPage(
        order: BookOrderModel,
        page: Int,
    ): Outcome<SearchPageModel, CatalogError> = when (source) {
        is BookListSource.Author -> getBooksByAuthor(source.id, order, page)
        is BookListSource.Theme -> getComicsByTheme(source.theme, ComicFilterModel(), order, page)
    }

    @AssistedFactory
    interface Factory {
        fun create(source: BookListSource): BookListViewModel
    }
}
