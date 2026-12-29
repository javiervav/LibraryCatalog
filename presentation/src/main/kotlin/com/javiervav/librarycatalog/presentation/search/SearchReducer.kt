package com.javiervav.librarycatalog.presentation.search

import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import com.javiervav.librarycatalog.presentation.common.toUIModel

internal fun reduce(state: SearchUIState, mutation: SearchMutation): SearchUIState =
    when (mutation) {
        is SearchMutation.SearchStarted -> SearchUIState.Loading(mutation.query)

        is SearchMutation.FirstPageLoaded ->
            if (mutation.page.books.isEmpty()) {
                SearchUIState.Empty(mutation.query)
            } else {
                SearchUIState.Results(
                    query = mutation.query,
                    books = mutation.page.books.map { it.toUIModel() },
                    totalCount = mutation.page.totalCount,
                    lastLoadedPage = 0,
                    hasMore = mutation.page.hasMore,
                )
            }

        is SearchMutation.FirstPageFailed ->
            SearchUIState.Error(mutation.query, mutation.error.toUIModel())

        // The next-page mutations only apply to Results; elsewhere the state is unchanged.
        SearchMutation.NextPageStarted -> when (state) {
            is SearchUIState.Results -> state.copy(nextPage = NextPageUIState.Loading)
            else -> state
        }

        is SearchMutation.NextPageLoaded -> when (state) {
            is SearchUIState.Results -> state.copy(
                books = state.books + mutation.page.books.map { it.toUIModel() },
                lastLoadedPage = state.lastLoadedPage + 1,
                hasMore = mutation.page.hasMore,
                nextPage = NextPageUIState.Idle,
            )
            else -> state
        }

        SearchMutation.NextPageFailed -> when (state) {
            is SearchUIState.Results -> state.copy(nextPage = NextPageUIState.Failed)
            else -> state
        }

        SearchMutation.SearchCleared -> SearchUIState.Initial
    }
