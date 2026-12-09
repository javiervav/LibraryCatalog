package com.javiervav.librarycatalog.data.model

internal data class SearchPageDto(
    val results: List<SearchResultDto>,
    val hasNextPage: Boolean,
    /** Total results of the search, or null if the total sentence is missing or unreadable. */
    val totalCount: Int?,
)
