package com.javiervav.librarycatalog.presentation.booklist

import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.ComicThemeModel

/** Where the books come from (ADR-072). */
sealed interface BookListSource {
    data class Author(val id: AuthorId) : BookListSource
    data class Theme(val theme: ComicThemeModel) : BookListSource
}

/** By year only: the order by popularity is not offered for the books of an author (ADR-071). */
private val AUTHOR_ORDERS = listOf(
    BookOrderUIModel.NEWEST_FIRST,
    BookOrderUIModel.OLDEST_FIRST,
)

/** A comic theme starts with the most popular ones (ADR-071). */
private val THEME_ORDERS = listOf(
    BookOrderUIModel.MOST_POPULAR,
    BookOrderUIModel.NEWEST_FIRST,
    BookOrderUIModel.OLDEST_FIRST,
)

private val THEME_FILTER_OPTIONS = FilterOptionsUIModel(
    origins = ComicOriginUIModel.entries,
    audiences = ComicAudienceUIModel.entries,
)

/** Manga is an origin itself: there is none to choose. */
private val MANGA_FILTER_OPTIONS = THEME_FILTER_OPTIONS.copy(origins = emptyList())

/** Options of the filter panel. Null: the list has no filter (books of an author). */
internal val BookListSource.filterOptions: FilterOptionsUIModel?
    get() = when (this) {
        is BookListSource.Author -> null
        is BookListSource.Theme ->
            if (theme == ComicThemeModel.MANGA) MANGA_FILTER_OPTIONS else THEME_FILTER_OPTIONS
    }

/** Orders offered in the menu, in menu order. The first one is the initial order. */
internal val BookListSource.orders: List<BookOrderUIModel>
    get() = when (this) {
        is BookListSource.Author -> AUTHOR_ORDERS
        is BookListSource.Theme -> THEME_ORDERS
    }
