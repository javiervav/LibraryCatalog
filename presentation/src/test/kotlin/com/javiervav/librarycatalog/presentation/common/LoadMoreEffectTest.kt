package com.javiervav.librarycatalog.presentation.common

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoadMoreEffectTest {

    @Test
    fun `is near the end from five books before the last one`() {
        assertFalse(isNearListEnd(lastVisibleIndex = 13, bookCount = 20, leadingItems = 0))
        assertTrue(isNearListEnd(lastVisibleIndex = 14, bookCount = 20, leadingItems = 0))
    }

    @Test
    fun `leading items shift the position of the last book`() {
        assertFalse(isNearListEnd(lastVisibleIndex = 14, bookCount = 20, leadingItems = 1))
        assertTrue(isNearListEnd(lastVisibleIndex = 15, bookCount = 20, leadingItems = 1))
    }

    @Test
    fun `is not near the end before the list is laid out`() {
        assertFalse(isNearListEnd(lastVisibleIndex = null, bookCount = 20, leadingItems = 0))
    }

    @Test
    fun `is at the end with no books, also with nothing visible`() {
        assertTrue(isNearListEnd(lastVisibleIndex = null, bookCount = 0, leadingItems = 0))
    }
}
