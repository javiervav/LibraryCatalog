package com.javiervav.librarycatalog.presentation.search

import com.javiervav.librarycatalog.presentation.common.BookSummaryUIModel
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.common.NextPageUIState

sealed interface SearchUIState {
    /** Design state 1. */
    data object Initial : SearchUIState

    /** Design state 2. No copy of previous results. */
    data class Loading(val query: String) : SearchUIState

    /** Design states 4 to 7. */
    data class Results(
        val query: String,
        /** Never empty. */
        val books: List<BookSummaryUIModel>,
        /** From the first page; null = not shown. */
        val totalCount: Int?,
        /** 0-based (ADR-014). */
        val lastLoadedPage: Int,
        val hasMore: Boolean,
        val nextPage: NextPageUIState = NextPageUIState.Idle,
    ) : SearchUIState

    /** Design state 8. */
    data class Empty(val query: String) : SearchUIState

    /** Design states 9 and 10. */
    data class Error(
        val query: String,
        val error: ErrorUIModel,
    ) : SearchUIState
}
