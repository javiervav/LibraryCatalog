package com.javiervav.librarycatalog.presentation.search

import androidx.lifecycle.viewModelScope
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.usecase.SearchBooksUseCase
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import com.javiervav.librarycatalog.presentation.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchBooks: SearchBooksUseCase,
) : MviViewModel<SearchUIState, SearchUIEvent, SearchMutation>(SearchUIState.Initial, ::reduce) {

    /** The only job of the current search: first page or any later page. */
    private var searchJob: Job? = null

    override fun onEvent(event: SearchUIEvent) {
        when (event) {
            is SearchUIEvent.Search -> search(event.query.trim())
            SearchUIEvent.LoadNextPage -> loadNextPage()
            SearchUIEvent.RetryNextPage -> {
                if ((state.value as? SearchUIState.Results)?.nextPage == NextPageUIState.Failed) {
                    loadNextPage(allowFailed = true)
                }
            }
            SearchUIEvent.Retry -> (state.value as? SearchUIState.Error)?.let { search(it.query) }
            SearchUIEvent.ClearSearch -> clearSearch()
        }
    }

    private fun search(query: String) {
        if (query.isEmpty()) return
        searchJob?.cancel()
        mutate(SearchMutation.SearchStarted(query))
        searchJob = viewModelScope.launch {
            when (val outcome = searchBooks(query, page = 0)) {
                is Outcome.Success -> mutate(SearchMutation.FirstPageLoaded(query, outcome.value))
                is Outcome.Failure -> mutate(SearchMutation.FirstPageFailed(query, outcome.error))
            }
        }
    }

    private fun clearSearch() {
        searchJob?.cancel()
        mutate(SearchMutation.SearchCleared)
    }

    private fun loadNextPage(allowFailed: Boolean = false) {
        val current = state.value as? SearchUIState.Results ?: return
        val allowed = current.nextPage == NextPageUIState.Idle ||
            (allowFailed && current.nextPage == NextPageUIState.Failed)
        if (!current.hasMore || !allowed) return
        mutate(SearchMutation.NextPageStarted)
        searchJob = viewModelScope.launch {
            when (val outcome = searchBooks(current.query, current.lastLoadedPage + 1)) {
                is Outcome.Success -> mutate(SearchMutation.NextPageLoaded(outcome.value))
                is Outcome.Failure -> mutate(SearchMutation.NextPageFailed)
            }
        }
    }
}
