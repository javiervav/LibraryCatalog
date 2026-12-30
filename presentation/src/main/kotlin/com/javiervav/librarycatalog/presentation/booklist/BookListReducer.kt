package com.javiervav.librarycatalog.presentation.booklist

import com.javiervav.librarycatalog.presentation.common.BookSummaryUIModel
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import com.javiervav.librarycatalog.presentation.common.toUIModel

internal fun reduce(state: BookListUIState, mutation: BookListMutation): BookListUIState =
    when (mutation) {
        BookListMutation.LoadStarted -> BookListUIState.Loading(
            order = state.order,
            reorder = (state as? BookListUIState.Error)?.reorder,
        )

        is BookListMutation.OrderChanged -> BookListUIState.Loading(
            order = mutation.order.toUIModel(),
            reorder = ReorderUIModel(
                count = when (state) {
                    is BookListUIState.Books -> state.shownCount
                    is BookListUIState.Loading -> state.reorder?.count
                    is BookListUIState.Error -> state.reorder?.count
                    is BookListUIState.Empty -> null
                },
            ),
        )

        is BookListMutation.FirstPageLoaded -> loaded(
            books = mutation.page.books.map { it.toUIModel() },
            announcedCount = mutation.page.totalCount,
            page = 0,
            hasMore = mutation.page.hasMore,
            order = state.order,
        )

        is BookListMutation.FirstPageFailed -> BookListUIState.Error(
            error = mutation.error.toUIModel(),
            order = state.order,
            reorder = (state as? BookListUIState.Loading)?.reorder,
        )

        // The next-page mutations only apply to Books; elsewhere the state is unchanged.
        BookListMutation.NextPageStarted -> when (state) {
            is BookListUIState.Books -> state.copy(nextPage = NextPageUIState.Loading)
            else -> state
        }

        is BookListMutation.NextPageLoaded -> when (state) {
            is BookListUIState.Books -> loaded(
                books = state.books + mutation.page.books.map { it.toUIModel() },
                announcedCount = state.announcedCount,
                page = state.lastLoadedPage + 1,
                hasMore = mutation.page.hasMore,
                order = state.order,
            )
            else -> state
        }

        BookListMutation.NextPageFailed -> when (state) {
            is BookListUIState.Books -> state.copy(nextPage = NextPageUIState.Failed)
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
): BookListUIState =
    if (books.isEmpty() && !hasMore) {
        BookListUIState.Empty(order)
    } else {
        BookListUIState.Books(
            books = books.distinctBy { it.id },
            announcedCount = announcedCount,
            lastLoadedPage = page,
            hasMore = hasMore,
            order = order,
        )
    }
