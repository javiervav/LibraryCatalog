package com.javiervav.librarycatalog.presentation.authorbooks

import com.javiervav.librarycatalog.presentation.common.BookSummaryUIModel
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import com.javiervav.librarycatalog.presentation.common.toUIModel

internal fun reduce(state: AuthorBooksUIState, mutation: AuthorBooksMutation): AuthorBooksUIState =
    when (mutation) {
        AuthorBooksMutation.LoadStarted -> AuthorBooksUIState.Loading

        is AuthorBooksMutation.FirstPageLoaded -> loaded(
            books = mutation.page.books.map { it.toUIModel() },
            announcedCount = mutation.page.totalCount,
            page = 0,
            hasMore = mutation.page.hasMore,
        )

        is AuthorBooksMutation.FirstPageFailed -> AuthorBooksUIState.Error(mutation.error.toUIModel())

        // The next-page mutations only apply to Books; elsewhere the state is unchanged.
        AuthorBooksMutation.NextPageStarted -> when (state) {
            is AuthorBooksUIState.Books -> state.copy(nextPage = NextPageUIState.Loading)
            else -> state
        }

        is AuthorBooksMutation.NextPageLoaded -> when (state) {
            is AuthorBooksUIState.Books -> loaded(
                books = state.books + mutation.page.books.map { it.toUIModel() },
                announcedCount = state.announcedCount,
                page = state.lastLoadedPage + 1,
                hasMore = mutation.page.hasMore,
            )
            else -> state
        }

        AuthorBooksMutation.NextPageFailed -> when (state) {
            is AuthorBooksUIState.Books -> state.copy(nextPage = NextPageUIState.Failed)
            else -> state
        }
    }

/** State after any loaded page. Repeated books keep their first position (ADR-066). */
private fun loaded(
    books: List<BookSummaryUIModel>,
    announcedCount: Int?,
    page: Int,
    hasMore: Boolean,
): AuthorBooksUIState =
    if (books.isEmpty() && !hasMore) {
        AuthorBooksUIState.Empty
    } else {
        AuthorBooksUIState.Books(
            books = books.distinctBy { it.id },
            announcedCount = announcedCount,
            lastLoadedPage = page,
            hasMore = hasMore,
        )
    }
