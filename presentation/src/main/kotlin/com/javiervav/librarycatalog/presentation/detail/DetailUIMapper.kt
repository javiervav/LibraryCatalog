package com.javiervav.librarycatalog.presentation.detail

import com.javiervav.librarycatalog.domain.model.BookCopyModel
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.CopyStatusModel
import com.javiervav.librarycatalog.presentation.common.ComicThemeUIModel
import com.javiervav.librarycatalog.presentation.common.shortTitleOf
import com.javiervav.librarycatalog.presentation.common.toModel

internal fun BookDetailModel.toUIModel(): BookDetailUIModel {
    val credits = creditLinesOf(title)
    return BookDetailUIModel(
        title = title,
        shortTitle = shortTitleOf(title),
        authors = authors,
        year = year,
        publisher = publisher,
        isbns = isbns,
        summary = summary,
        copies = copies.map { it.toUIModel() },
        availableCopies = copies.count { it.status is CopyStatusModel.Available },
        showCopiesSummary = copies.size >= 2,
        showDataSection = credits.isNotEmpty() || publisher != null || isbns.isNotEmpty(),
        coverIsbn = coverIsbn,
        localCoverId = localCoverId,
        authorLinks = linkedAuthors.map { AuthorLinkUIModel(it.id.value, authorDisplayName(it.name)) },
        credits = credits,
        // Walks the tiles, not the set of the model, to get the order of Explore.
        themes = ComicThemeUIModel.entries.filter { it.toModel() in themes },
    )
}

internal fun BookCopyModel.toUIModel(): BookCopyUIModel = BookCopyUIModel(
    status = status.toUIModel(),
    callNumber = callNumber,
    location = location,
)

internal fun CopyStatusModel.toUIModel(): CopyStatusUIModel = when (this) {
    CopyStatusModel.Available -> CopyStatusUIModel.Available
    is CopyStatusModel.CheckedOut -> CopyStatusUIModel.CheckedOut(dueDate)
    is CopyStatusModel.Unavailable -> CopyStatusUIModel.Other(label)
}
