package com.javiervav.librarycatalog.presentation.search

import com.javiervav.librarycatalog.presentation.common.ErrorUIModel

data class BookSummaryUIModel(
    val id: String,
    val title: String,
    /** Null if the record has no author. */
    val firstAuthor: String?,
    /** Design: "{first author} y otros". */
    val hasMoreAuthors: Boolean,
    val year: String?,
    val isAvailable: Boolean,
    /** Valid ISBN-13 for the cover, or null (no cover). */
    val coverIsbn: String?,
    /** Rede local record for the cover, non-null only if coverIsbn is null. */
    val localCoverId: String?,
)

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

sealed interface NextPageUIState {
    data object Idle : NextPageUIState

    /** Design state 6. */
    data object Loading : NextPageUIState

    /** Design state 7. Same message for any error, so the error type is not kept. */
    data object Failed : NextPageUIState
}
