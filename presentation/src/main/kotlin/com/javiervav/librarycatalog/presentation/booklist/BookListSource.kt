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

/** Orders offered in the menu, in menu order. The first one is the initial order. */
internal val BookListSource.orders: List<BookOrderUIModel>
    get() = when (this) {
        is BookListSource.Author -> AUTHOR_ORDERS
        is BookListSource.Theme -> THEME_ORDERS
    }
