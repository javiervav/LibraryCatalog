package com.javiervav.librarycatalog.domain.model

/** One page of results for infinite scroll. */
data class SearchPageModel(
    val books: List<BookSummaryModel>,
    val hasMore: Boolean,
    /** Total results of the search, or null if it could not be read. Never an error. */
    val totalCount: Int?,
)
