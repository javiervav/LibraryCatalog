package com.javiervav.librarycatalog.presentation.detail

import com.javiervav.librarycatalog.domain.model.BookCopyModel
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.CopyStatusModel
import com.javiervav.librarycatalog.domain.model.hasChildrenList
import com.javiervav.librarycatalog.presentation.common.ChildrenThemeUIModel
import com.javiervav.librarycatalog.presentation.common.ComicThemeUIModel
import com.javiervav.librarycatalog.presentation.common.ThemeTargetUIModel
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
        themes = themeTargets(),
    )
}

/**
 * The pills of the book, in screen order and without repeated names (ui-models.md, 5n). A book that
 * is not for children has its comic themes. A book for children has its comic themes, leading to
 * lists for children, and after them the children's ones still missing.
 */
private fun BookDetailModel.themeTargets(): List<ThemeTargetUIModel> {
    // Walks the tiles, not the sets of the model, to get the order of Explore.
    val comics = ComicThemeUIModel.entries.filter { it.toModel() in themes }
    if (!isForChildren) return comics.map { ThemeTargetUIModel.Comics(it) }
    val children = ChildrenThemeUIModel.entries
        .filter { it.toModel() in childrenThemes }
        .map { ThemeTargetUIModel.Children(it) }
    // A name of both sides stays once, where the comic one is.
    return (comics.mapNotNull { it.toTargetForChildren() } + children).distinct()
}

/** Where a comic theme leads in a book for children. Null: it has no pill there (ADR-082). */
private fun ComicThemeUIModel.toTargetForChildren(): ThemeTargetUIModel? = when (this) {
    // The two names of both sides: their pill opens the children's list.
    ComicThemeUIModel.ADVENTURE -> ThemeTargetUIModel.Children(ChildrenThemeUIModel.ADVENTURE)
    ComicThemeUIModel.HUMOR -> ThemeTargetUIModel.Children(ChildrenThemeUIModel.HUMOR)
    else -> ThemeTargetUIModel.ChildrenComics(this).takeIf { toModel().hasChildrenList }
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
