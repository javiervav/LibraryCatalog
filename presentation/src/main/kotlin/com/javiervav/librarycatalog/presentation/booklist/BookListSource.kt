package com.javiervav.librarycatalog.presentation.booklist

import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.ChildrenListModel
import com.javiervav.librarycatalog.domain.model.ChildrenThemeModel
import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import com.javiervav.librarycatalog.domain.model.includesUpTo5
import com.javiervav.librarycatalog.presentation.R

/** Where the books come from (ADR-072). */
sealed interface BookListSource {
    data class Author(val id: AuthorId) : BookListSource
    data class Theme(val theme: ComicThemeModel) : BookListSource

    /** Books for children: a children's theme, or the comics of a comic theme from 6 to 13. */
    data class Children(val list: ChildrenListModel) : BookListSource
}

/** By year only: the order by popularity is not offered for the books of an author (ADR-071). */
private val AUTHOR_ORDERS = listOf(
    BookOrderUIModel.NEWEST_FIRST,
    BookOrderUIModel.OLDEST_FIRST,
)

/** A theme, of comics or for children, starts with the most popular ones (ADR-071). */
private val THEME_ORDERS = listOf(
    BookOrderUIModel.MOST_POPULAR,
    BookOrderUIModel.NEWEST_FIRST,
    BookOrderUIModel.OLDEST_FIRST,
)

private val THEME_FILTER_OPTIONS = FilterOptionsUIModel(
    origins = ComicOriginUIModel.entries,
    audiences = ComicAudienceUIModel.entries,
    ages = emptyList(),
    showsComicAgeHint = false,
)

/** Manga is an origin itself: there is none to choose. */
private val MANGA_FILTER_OPTIONS = THEME_FILTER_OPTIONS.copy(origins = emptyList())

/**
 * A list for children is narrowed by age, not by origin or audience. The lists that start at 6 do
 * not offer "0 a 5", and only the "Cómic" tile says why (explorar-infantil.md, sections 6 and 12).
 */
private fun ChildrenListModel.filterOptions() = FilterOptionsUIModel(
    origins = emptyList(),
    audiences = emptyList(),
    ages = ChildrenAgeUIModel.entries
        .filter { includesUpTo5 || it != ChildrenAgeUIModel.UP_TO_5 },
    showsComicAgeHint = this == ChildrenListModel.Theme(ChildrenThemeModel.COMIC),
)

/** Options of the filter panel. Null: the list has no filter (books of an author). */
internal val BookListSource.filterOptions: FilterOptionsUIModel?
    get() = when (this) {
        is BookListSource.Author -> null
        is BookListSource.Theme ->
            if (theme == ComicThemeModel.MANGA) MANGA_FILTER_OPTIONS else THEME_FILTER_OPTIONS
        is BookListSource.Children -> list.filterOptions()
    }

/** Orders offered in the menu, in menu order. The first one is the initial order. */
internal val BookListSource.orders: List<BookOrderUIModel>
    get() = when (this) {
        is BookListSource.Author -> AUTHOR_ORDERS
        is BookListSource.Theme, is BookListSource.Children -> THEME_ORDERS
    }

/** Text of a children's list with no book at all (explorar-infantil.md, section 8). */
internal val BookListSource.Children.emptyTextRes: Int
    get() = R.string.childrenbooks_empty
