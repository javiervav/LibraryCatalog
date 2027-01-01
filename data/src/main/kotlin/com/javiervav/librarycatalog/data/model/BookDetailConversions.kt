package com.javiervav.librarycatalog.data.model

import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.AuthorModel
import com.javiervav.librarycatalog.domain.model.BookCopyModel
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.CopyStatusModel

/** Fallback label of an unavailable copy for which the OPAC gives no status text (contracts.md, section 4). */
internal const val UNAVAILABLE_FALLBACK_LABEL = "No disponible"

private const val CHECKED_OUT_STATUS_CLASS = "checkedout"

/** Keeps only the copies of the target library, in the original order. */
internal fun BookDetailDto.toModel(): BookDetailModel {
    val coverIsbn = coverIsbnFrom(isbns)
    return BookDetailModel(
        id = BookId(biblionumber),
        title = title,
        authors = authors,
        year = rawDate?.let(::normalizeYear),
        publisher = publisher,
        isbns = isbns,
        summary = summary,
        copies = items.filter { it.isFromTargetLibrary() }.map { it.toModel() },
        coverIsbn = coverIsbn,
        localCoverId = localCoverIdFor(coverIsbn, hasLocalCoverSlot, biblionumber),
        linkedAuthors = linkedAuthors.map { it.toModel() },
        themes = comicThemesOf(subjects),
        isForChildren = items.any { it.isInChildrenRoom() },
        childrenThemes = childrenThemesOf(subjects),
    )
}

internal fun AuthorDto.toModel(): AuthorModel = AuthorModel(id = AuthorId(authorityId), name = name)

internal fun ItemDto.toModel(): BookCopyModel = BookCopyModel(
    status = toStatus(),
    callNumber = callNumber,
    location = shelvingLocation,
)

private fun ItemDto.toStatus(): CopyStatusModel = when {
    isAvailable() -> CopyStatusModel.Available
    statusClass == CHECKED_OUT_STATUS_CLASS -> CopyStatusModel.CheckedOut(dueDate?.takeIf { it.isNotBlank() })
    else -> CopyStatusModel.Unavailable(statusLabel?.takeIf { it.isNotBlank() } ?: UNAVAILABLE_FALLBACK_LABEL)
}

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
    isbns = isbns,
    hasLocalCoverSlot = hasLocalCoverSlot,
)
