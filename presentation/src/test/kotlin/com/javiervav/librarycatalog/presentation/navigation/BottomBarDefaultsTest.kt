package com.javiervav.librarycatalog.presentation.navigation

import kotlin.test.Test
import kotlin.test.assertEquals

class BottomBarDefaultsTest {
    @Test
    fun `the bar follows the font scale of the system up to 120 percent`() {
        assertEquals(0.85f, cappedFontScale(0.85f))
        assertEquals(1f, cappedFontScale(1f))
        assertEquals(1.2f, cappedFontScale(1.2f))
    }

    @Test
    fun `the bar does not grow above 120 percent`() {
        assertEquals(1.2f, cappedFontScale(1.3f))
        assertEquals(1.2f, cappedFontScale(2f))
    }
}
