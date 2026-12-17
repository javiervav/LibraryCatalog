package com.javiervav.librarycatalog.data.model

import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.BookSummaryModel
import com.javiervav.librarycatalog.domain.model.SearchPageModel

internal fun SearchPageDto.toModel(): SearchPageModel = SearchPageModel(
    books = results.map { it.toModel() },
    hasMore = hasNextPage,
    totalCount = totalCount,
)

/** The title is kept raw, statement of responsibility included (decision of 2026-12-09). */
internal fun SearchResultDto.toModel(): BookSummaryModel {
    val coverIsbn = coverIsbnFrom(isbns)
    return BookSummaryModel(
        id = BookId(biblionumber),
        title = title,
        authors = authors,
        year = rawDate?.let(::normalizeYear),
        isAvailable = availableAtTargetLibrary,
        coverIsbn = coverIsbn,
        localCoverId = localCoverIdFor(coverIsbn, hasLocalCoverSlot, biblionumber),
    )
}

/** Removes ISBD punctuation around a date (", 2020" -> "2020"). Blank gives null. */
internal fun normalizeYear(rawDate: String): String? =
    rawDate.trim { it.isWhitespace() || it in ISBD_PUNCTUATION }.ifEmpty { null }

private const val ISBD_PUNCTUATION = ",.;:/"
