package com.javiervav.librarycatalog.presentation.comicnews

import com.javiervav.librarycatalog.domain.model.ComicNewsPageModel
import com.javiervav.librarycatalog.presentation.common.NextPageUIState

internal fun reduce(state: ComicNewsUIState, mutation: ComicNewsMutation): ComicNewsUIState =
    when (mutation) {
        is ComicNewsMutation.StatusChanged -> state.copy(header = mutation.status.toUIModel())

        ComicNewsMutation.LoadStarted -> state.copy(content = ComicNewsContentUIState.Loading)

        is ComicNewsMutation.FirstPageLoaded -> state.copy(content = mutation.page.toContentUIState())

        is ComicNewsMutation.FirstPageFailed ->
            state.copy(content = mutation.error.toContentUIState())

        // The next-page mutations only apply to Books; elsewhere the state is unchanged.
        ComicNewsMutation.NextPageStarted ->
            state.updateBooks { it.copy(nextPage = NextPageUIState.Loading) }

        is ComicNewsMutation.NextPageLoaded -> state.updateBooks { content ->
            content.copy(
                // A repeated id would be a repeated key in the grid (ADR-060).
                books = (content.books + mutation.page.books.map { it.toUIModel() })
                    .distinctBy { it.id },
                lastLoadedPage = content.lastLoadedPage + 1,
                hasMore = mutation.page.hasMore,
                nextPage = NextPageUIState.Idle,
            )
        }

        ComicNewsMutation.NextPageFailed ->
            state.updateBooks { it.copy(nextPage = NextPageUIState.Failed) }
    }

private fun ComicNewsPageModel.toContentUIState(): ComicNewsContentUIState =
    if (books.isEmpty()) {
        ComicNewsContentUIState.Empty
    } else {
        ComicNewsContentUIState.Books(
            books = books.map { it.toUIModel() }.distinctBy { it.id },
            lastLoadedPage = 0,
            hasMore = hasMore,
        )
    }

private inline fun ComicNewsUIState.updateBooks(
    transform: (ComicNewsContentUIState.Books) -> ComicNewsContentUIState.Books,
): ComicNewsUIState = when (val current = content) {
    is ComicNewsContentUIState.Books -> copy(content = transform(current))
    else -> this
}
