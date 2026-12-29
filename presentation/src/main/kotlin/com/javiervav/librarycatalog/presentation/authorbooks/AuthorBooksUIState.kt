package com.javiervav.librarycatalog.presentation.authorbooks

import com.javiervav.librarycatalog.presentation.common.BookSummaryUIModel
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.common.NextPageUIState

sealed interface AuthorBooksUIState {
    /** Design state 2. Initial state. */
    data object Loading : AuthorBooksUIState

    /** Design states 1, 3 and 4. */
    data class Books(
        /** Unique ids. Empty only while [hasMore]: a page may contain just the source book. */
        val books: List<BookSummaryUIModel>,
        /** Announced total without the source book, or null. */
        val announcedCount: Int?,
        /**
         * 0-based (ADR-014). Grows with every loaded page, also with one that adds no book, so the
         * end-of-list detection must react to it and not only to the number of books.
         */
        val lastLoadedPage: Int,
        val hasMore: Boolean,
        val nextPage: NextPageUIState = NextPageUIState.Idle,
    ) : AuthorBooksUIState {
        /** Real number once the list is complete; the announced one until then. Null: not shown. */
        val shownCount: Int?
            get() = if (hasMore) announcedCount?.coerceAtLeast(books.size) else books.size
    }

    /** Design state 7. */
    data object Empty : AuthorBooksUIState

    /** Design states 5 and 6. */
    data class Error(val error: ErrorUIModel) : AuthorBooksUIState
}
