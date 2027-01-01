package com.javiervav.librarycatalog.presentation.booklist

import androidx.lifecycle.viewModelScope
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.usecase.GetBooksByAuthorUseCase
import com.javiervav.librarycatalog.domain.usecase.GetChildrenBooksUseCase
import com.javiervav.librarycatalog.domain.usecase.GetComicsByThemeUseCase
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import com.javiervav.librarycatalog.presentation.mvi.MviViewModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.Year
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = BookListViewModel.Factory::class)
class BookListViewModel @AssistedInject constructor(
    @Assisted private val source: BookListSource,
    private val getBooksByAuthor: GetBooksByAuthorUseCase,
    private val getComicsByTheme: GetComicsByThemeUseCase,
    private val getChildrenBooks: GetChildrenBooksUseCase,
) : MviViewModel<BookListUIState, BookListUIEvent, BookListMutation>(
    BookListUIState.Loading(
        order = source.orders.first(),
        filter = BookListFilterUIModel(),
        currentYear = Year.now(Clock.systemDefaultZone()).value,
    ),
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
            is BookListUIEvent.ApplyFilter -> applyFilter(event.filter)
            is BookListUIEvent.RemoveFilter ->
                applyFilter(state.value.filter.without(event.criterion))
            BookListUIEvent.ClearFilters -> applyFilter(BookListFilterUIModel())
        }
    }

    /** Ignored for the active order and where there is no order control. */
    private fun changeOrder(order: BookOrderUIModel) {
        val current = state.value
        if (!current.hasControls() || current.order == order) return
        loadJob?.cancel()
        mutate(BookListMutation.OrderChanged(order.toModel()))
        loadFirstPage()
    }

    /**
     * Ignored in a list without filter, for the filter already applied and where there is no filter
     * control. "Only available" alone asks for nothing: the books loaded, or on their way, stay.
     */
    private fun applyFilter(filter: BookListFilterUIModel) {
        val current = state.value
        val applied = filter.normalized()
        if (source.filterOptions == null || applied == current.filter) return
        if (!current.hasControls()) return
        val keepsLoad = current.keepsLoadWith(applied)
        mutate(BookListMutation.FilterChanged(applied))
        if (!keepsLoad) loadFirstPage()
    }

    /** The order and filter controls are there by the rule of the order, or with a filter on. */
    private fun BookListUIState.hasControls(): Boolean = filter.isActive || when (this) {
        is BookListUIState.Books -> true
        is BookListUIState.Loading -> reorder != null
        is BookListUIState.Error -> reorder != null
        is BookListUIState.Empty -> false
    }

    private fun loadFirstPage() {
        loadJob?.cancel()
        val requested = state.value
        loadJob = viewModelScope.launch {
            when (val outcome = requestPage(requested, page = 0)) {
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
            when (val outcome = requestPage(current, current.lastLoadedPage + 1)) {
                is Outcome.Success -> mutate(BookListMutation.NextPageLoaded(outcome.value))
                is Outcome.Failure -> mutate(BookListMutation.NextPageFailed)
            }
        }
    }

    /**
     * One page of the books of [source], for the first page and the following ones, with the order
     * and the filter of [requested].
     */
    private suspend fun requestPage(
        requested: BookListUIState,
        page: Int,
    ): Outcome<SearchPageModel, CatalogError> {
        val order = requested.order.toModel()
        return when (source) {
            is BookListSource.Author -> getBooksByAuthor(source.id, order, page)
            is BookListSource.Theme -> {
                val filter = requested.filter.toModel(requested.currentYear)
                getComicsByTheme(source.theme, filter, order, page)
            }
            is BookListSource.Children -> {
                val filter = requested.filter.toChildrenModel(requested.currentYear)
                getChildrenBooks(source.list, filter, order, page)
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(source: BookListSource): BookListViewModel
    }
}
