package com.javiervav.librarycatalog.presentation.booklist

import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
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

    @Test
    fun `the books of an author have no filter`() {
        assertNull(BookListSource.Author(AuthorId("109788")).filterOptions)
    }

    @Test
    fun `every theme but manga offers the three origins and the three audiences`() {
        ComicThemeModel.entries.filterNot { it == ComicThemeModel.MANGA }.forEach { theme ->
            assertEquals(
                FilterOptionsUIModel(
                    origins = listOf(
                        ComicOriginUIModel.EUROPEAN,
                        ComicOriginUIModel.AMERICAN,
                        ComicOriginUIModel.MANGA,
                    ),
                    audiences = listOf(
                        ComicAudienceUIModel.ADULT,
                        ComicAudienceUIModel.TEEN,
                        ComicAudienceUIModel.CHILDREN,
                    ),
                ),
                BookListSource.Theme(theme).filterOptions,
            )
        }
    }

    @Test
    fun `manga offers no origin`() {
        val options = BookListSource.Theme(ComicThemeModel.MANGA).filterOptions

        assertEquals(emptyList(), options?.origins)
        assertEquals(ComicAudienceUIModel.entries.toList(), options?.audiences)
    }
}
