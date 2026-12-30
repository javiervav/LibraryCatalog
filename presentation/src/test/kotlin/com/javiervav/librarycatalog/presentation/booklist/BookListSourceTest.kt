package com.javiervav.librarycatalog.presentation.booklist

import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class BookListSourceTest {

    @Test
    fun `the books of an author offer only the two orders by year, newest first`() {
        assertEquals(
            listOf(BookOrderUIModel.NEWEST_FIRST, BookOrderUIModel.OLDEST_FIRST),
            BookListSource.Author(AuthorId("109788")).orders,
        )
    }

    @Test
    fun `the orders of an author are the same list every time`() {
        assertSame(
            BookListSource.Author(AuthorId("109788")).orders,
            BookListSource.Author(AuthorId("168761")).orders,
        )
    }

    @Test
    fun `every theme offers popularity first and then the two orders by year`() {
        ComicThemeModel.entries.forEach { theme ->
            assertEquals(
                listOf(
                    BookOrderUIModel.MOST_POPULAR,
                    BookOrderUIModel.NEWEST_FIRST,
                    BookOrderUIModel.OLDEST_FIRST,
                ),
                BookListSource.Theme(theme).orders,
            )
        }
    }

    @Test
    fun `the orders of a theme are the same list every time`() {
        assertSame(
            BookListSource.Theme(ComicThemeModel.HORROR).orders,
            BookListSource.Theme(ComicThemeModel.MANGA).orders,
        )
    }
}
