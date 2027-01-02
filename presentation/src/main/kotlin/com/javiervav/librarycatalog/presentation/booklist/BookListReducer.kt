package com.javiervav.librarycatalog.presentation.booklist

import com.javiervav.librarycatalog.presentation.common.BookSummaryUIModel
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import com.javiervav.librarycatalog.presentation.common.toUIModel

internal fun reduce(state: BookListUIState, mutation: BookListMutation): BookListUIState =
    when (mutation) {
        BookListMutation.LoadStarted -> BookListUIState.Loading(
            order = state.order,
            reorder = (state as? BookListUIState.Error)?.reorder,
            filter = state.filter,
            currentYear = state.currentYear,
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
            filter = state.filter,
            currentYear = state.currentYear,
        )

        is BookListMutation.FilterChanged -> when {
            state is BookListUIState.Books && state.keepsLoadWith(mutation.filter) ->
                state.copy(filter = mutation.filter)
            state is BookListUIState.Loading && state.keepsLoadWith(mutation.filter) ->
                state.copy(filter = mutation.filter)
            state is BookListUIState.Empty && state.keepsLoadWith(mutation.filter) ->
                state.copy(filter = mutation.filter)
            else -> BookListUIState.Loading(
                order = state.order,
                // No number: the one on screen belongs to the previous filter.
                reorder = ReorderUIModel(count = null),
                filter = mutation.filter,
                currentYear = state.currentYear,
            )
        }

        is BookListMutation.FirstPageLoaded -> loaded(
            previous = state,
            books = mutation.page.books.map { it.toUIModel() },
            announcedCount = mutation.page.totalCount,
            page = 0,
            hasMore = mutation.page.hasMore,
        )

        is BookListMutation.FirstPageFailed -> BookListUIState.Error(
            error = mutation.error.toUIModel(),
            order = state.order,
            reorder = (state as? BookListUIState.Loading)?.reorder,
            filter = state.filter,
            currentYear = state.currentYear,
        )

        // The next-page mutations only apply to Books; elsewhere the state is unchanged.
        BookListMutation.NextPageStarted -> when (state) {
            is BookListUIState.Books -> state.copy(nextPage = NextPageUIState.Loading)
            else -> state
        }

        is BookListMutation.NextPageLoaded -> when (state) {
            is BookListUIState.Books -> loaded(
                previous = state,
                books = state.books + mutation.page.books.map { it.toUIModel() },
                announcedCount = state.announcedCount,
                page = state.lastLoadedPage + 1,
                hasMore = mutation.page.hasMore,
            )
            else -> state
        }

        BookListMutation.NextPageFailed -> when (state) {
            is BookListUIState.Books -> state.copy(nextPage = NextPageUIState.Failed)
            else -> state
        }
    }

/**
 * Whether [filter] can be applied without asking the catalog again: nothing but "only available"
 * changes, which works over the loaded books (ADR-079), and they are loaded, on their way or known
 * to be none. After a failure there is nothing to work over.
 */
internal fun BookListUIState.keepsLoadWith(filter: BookListFilterUIModel): Boolean =
    filter == this.filter.copy(onlyAvailable = filter.onlyAvailable) &&
        this !is BookListUIState.Error

/**
 * State after any loaded page, with the order and the filter of the [previous] one. Repeated books
 * keep their first position (ADR-066).
 */
private fun loaded(
    previous: BookListUIState,
    books: List<BookSummaryUIModel>,
    announcedCount: Int?,
    page: Int,
    hasMore: Boolean,
): BookListUIState =
    if (books.isEmpty() && !hasMore) {
        BookListUIState.Empty(previous.order, previous.filter, previous.currentYear)
    } else {
        BookListUIState.Books(
            books = books.distinctBy { it.id },
            announcedCount = announcedCount,
            lastLoadedPage = page,
            hasMore = hasMore,
            order = previous.order,
            filter = previous.filter,
            currentYear = previous.currentYear,
        )
    }
