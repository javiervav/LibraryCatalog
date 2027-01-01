package com.javiervav.librarycatalog.domain.model

/** What a children's list contains. */
sealed interface ChildrenListModel {
    data class Theme(val theme: ChildrenThemeModel) : ChildrenListModel

    /** Comics of [theme], from 6 to 13. */
    data class Comics(val theme: ComicThemeModel) : ChildrenListModel
}

/** False for Theme(COMIC) and for Comics: they start at 6. */
val ChildrenListModel.includesUpTo5: Boolean
    get() = when (this) {
        is ChildrenListModel.Theme -> theme != ChildrenThemeModel.COMIC
        is ChildrenListModel.Comics -> false
    }
