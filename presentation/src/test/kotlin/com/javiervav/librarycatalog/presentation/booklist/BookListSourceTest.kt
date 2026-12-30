package com.javiervav.librarycatalog.presentation.booklist

import com.javiervav.librarycatalog.domain.model.AuthorId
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
}
