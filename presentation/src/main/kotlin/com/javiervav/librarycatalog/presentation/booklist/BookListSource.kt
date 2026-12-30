package com.javiervav.librarycatalog.presentation.booklist

import com.javiervav.librarycatalog.domain.model.AuthorId

/** Where the books come from (ADR-072). */
sealed interface BookListSource {
    data class Author(val id: AuthorId) : BookListSource
}

/** Orders offered in the menu, in menu order. The first one is the initial order. */
internal val BookListSource.orders: List<BookOrderUIModel>
    get() = when (this) {
        is BookListSource.Author -> listOf(
            BookOrderUIModel.NEWEST_FIRST,
            BookOrderUIModel.OLDEST_FIRST,
        )
    }
