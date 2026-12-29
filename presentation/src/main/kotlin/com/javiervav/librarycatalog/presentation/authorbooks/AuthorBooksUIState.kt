package com.javiervav.librarycatalog.presentation.authorbooks

import com.javiervav.librarycatalog.presentation.common.BookSummaryUIModel
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.common.NextPageUIState

/** Order shown in the menu. Converted to and from BookOrderModel in AuthorBooksUIMapper.kt. */
enum class BookOrderUIModel { NEWEST_FIRST, OLDEST_FIRST }

/** The list is being requested again in another order. [count]: number seen before the change, or null. */
data class ReorderUIModel(val count: Int?)

sealed interface AuthorBooksUIState {
    val order: BookOrderUIModel

    /** Design state 2. Initial state. [reorder] null: first load, without number or order control. */
    data class Loading(
        override val order: BookOrderUIModel = BookOrderUIModel.NEWEST_FIRST,
        val reorder: ReorderUIModel? = null,
    ) : AuthorBooksUIState

    /** Design states 1, 3 and 4. */
    data class Books(
        /** Unique ids. Empty only while [hasMore]. */
        val books: List<BookSummaryUIModel>,
        /** Announced total, or null. */
        val announcedCount: Int?,
        /**
         * 0-based (ADR-014). Grows with every loaded page, also with one that adds no book, so the
         * end-of-list detection must react to it and not only to the number of books.
         */
        val lastLoadedPage: Int,
        val hasMore: Boolean,
        val nextPage: NextPageUIState = NextPageUIState.Idle,
        override val order: BookOrderUIModel = BookOrderUIModel.NEWEST_FIRST,
    ) : AuthorBooksUIState {
        /** False with a single book. */
        val showsOrder: Boolean
            get() = hasMore || books.size > 1

        /** Real number once the list is complete; the announced one until then. Null: not shown. */
        val shownCount: Int?
            get() = if (hasMore) announcedCount?.coerceAtLeast(books.size) else books.size
    }

    /** Design state 7. */
    data class Empty(override val order: BookOrderUIModel) : AuthorBooksUIState

    /** Design states 5 and 6. [reorder] not null: the order control stays above the message, without the number. */
    data class Error(
        val error: ErrorUIModel,
        override val order: BookOrderUIModel,
        val reorder: ReorderUIModel?,
    ) : AuthorBooksUIState
}
