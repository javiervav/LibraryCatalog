package com.javiervav.librarycatalog.presentation.common

/** Where a theme leads: a tile of Explore or a pill of the book detail. */
sealed interface ThemeTargetUIModel {
    /** Every comic of a theme. */
    data class Comics(val theme: ComicThemeUIModel) : ThemeTargetUIModel

    /** The books for children of a children's theme. */
    data class Children(val theme: ChildrenThemeUIModel) : ThemeTargetUIModel

    /** The comics for children, from 6 to 13, of a comic theme. Never EROTIC (ADR-082). */
    data class ChildrenComics(val theme: ComicThemeUIModel) : ThemeTargetUIModel
}
