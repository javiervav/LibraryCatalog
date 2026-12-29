package com.javiervav.librarycatalog.presentation.authorbooks

import com.javiervav.librarycatalog.presentation.common.BookSummaryUIModel
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import com.javiervav.librarycatalog.presentation.common.toUIModel

internal fun reduce(state: AuthorBooksUIState, mutation: AuthorBooksMutation): AuthorBooksUIState =
    when (mutation) {
        AuthorBooksMutation.LoadStarted -> AuthorBooksUIState.Loading(
            order = state.order,
            reorder = (state as? AuthorBooksUIState.Error)?.reorder,
        )

        is AuthorBooksMutation.OrderChanged -> AuthorBooksUIState.Loading(
            order = mutation.order.toUIModel(),
            reorder = ReorderUIModel(
                count = when (state) {
                    is AuthorBooksUIState.Books -> state.shownCount
                    is AuthorBooksUIState.Loading -> state.reorder?.count
                    is AuthorBooksUIState.Error -> state.reorder?.count
                    is AuthorBooksUIState.Empty -> null
                },
            ),
        )

        is AuthorBooksMutation.FirstPageLoaded -> loaded(
            books = mutation.page.books.map { it.toUIModel() },
            announcedCount = mutation.page.totalCount,
            page = 0,
            hasMore = mutation.page.hasMore,
            order = state.order,
        )

        is AuthorBooksMutation.FirstPageFailed -> AuthorBooksUIState.Error(
            error = mutation.error.toUIModel(),
            order = state.order,
            reorder = (state as? AuthorBooksUIState.Loading)?.reorder,
        )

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
                order = state.order,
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
    order: BookOrderUIModel,
): AuthorBooksUIState =
    if (books.isEmpty() && !hasMore) {
        AuthorBooksUIState.Empty(order)
    } else {
        AuthorBooksUIState.Books(
            books = books.distinctBy { it.id },
            announcedCount = announcedCount,
            lastLoadedPage = page,
            hasMore = hasMore,
            order = order,
        )
    }
