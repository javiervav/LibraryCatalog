package com.javiervav.librarycatalog.presentation.comicnews

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ComicNewsLayoutTest {
    @Test
    fun `shows three columns on a regular window`() {
        assertEquals(3, comicNewsColumns(360.dp, 1f))
        assertEquals(3, comicNewsColumns(340.dp, 1.15f))
    }

    @Test
    fun `shows two columns on a narrow window`() {
        assertEquals(2, comicNewsColumns(339.dp, 1f))
    }

    @Test
    fun `shows two columns with a font of 130 percent or more`() {
        assertEquals(2, comicNewsColumns(360.dp, 1.3f))
        assertEquals(2, comicNewsColumns(600.dp, 2f))
    }

    @Test
    fun `is not near the end before the grid is laid out`() {
        assertFalse(isNearComicNewsEnd(lastVisibleItemIndex = null, bookCount = 20))
    }

    @Test
    fun `is near the end with five books left below the last visible one`() {
        // Item 0 is the header: item 15 is the book at position 14, with 5 books after it.
        assertTrue(isNearComicNewsEnd(lastVisibleItemIndex = 15, bookCount = 20))
        assertFalse(isNearComicNewsEnd(lastVisibleItemIndex = 14, bookCount = 20))
    }

    @Test
    fun `is near the end when the footer is visible`() {
        assertTrue(isNearComicNewsEnd(lastVisibleItemIndex = 21, bookCount = 20))
    }
}
