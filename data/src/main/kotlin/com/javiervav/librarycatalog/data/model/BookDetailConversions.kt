package com.javiervav.librarycatalog.data.model

/**
 * Single-result search (ADR-030): the title is kept raw, like in [SearchResultDto] built by the
 * results parser, and the availability uses the same shared rules as the detail screen.
 */
internal fun BookDetailDto.toSearchResultDto(): SearchResultDto = SearchResultDto(
    biblionumber = biblionumber,
    title = title,
    authors = authors,
    rawDate = rawDate,
    availableAtTargetLibrary = items.any { it.isFromTargetLibrary() && it.isAvailable() },
)
