package com.javiervav.librarycatalog.domain.model

/** What a children's list contains. */
sealed interface ChildrenListModel {
    data class Theme(val theme: ChildrenThemeModel) : ChildrenListModel

    /** Comics of [theme], from 6 to 13. Requires [hasChildrenList] (IllegalArgumentException). */
    data class Comics(val theme: ComicThemeModel) : ChildrenListModel {
        init {
            require(theme.hasChildrenList) { "No children's list of $theme comics" }
        }
    }
}

/** False only for EROTIC (ADR-082). */
val ComicThemeModel.hasChildrenList: Boolean
    get() = this != ComicThemeModel.EROTIC

/** False for Theme(COMIC) and for Comics: they start at 6. */
val ChildrenListModel.includesUpTo5: Boolean
    get() = when (this) {
        is ChildrenListModel.Theme -> theme != ChildrenThemeModel.COMIC
        is ChildrenListModel.Comics -> false
    }
