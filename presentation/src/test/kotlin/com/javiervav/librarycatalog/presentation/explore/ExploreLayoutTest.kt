package com.javiervav.librarycatalog.presentation.explore

import kotlin.test.Test
import kotlin.test.assertEquals

class ExploreLayoutTest {
    @Test
    fun `shows two columns below a font of 130 percent`() {
        assertEquals(2, exploreColumns(1f))
        assertEquals(2, exploreColumns(1.15f))
        assertEquals(2, exploreColumns(1.28f))
    }

    @Test
    fun `shows one column with a font of 130 percent or more`() {
        assertEquals(1, exploreColumns(1.29f))
        assertEquals(1, exploreColumns(1.3f))
        assertEquals(1, exploreColumns(2f))
    }
}
