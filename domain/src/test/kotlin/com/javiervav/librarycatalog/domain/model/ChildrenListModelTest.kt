package com.javiervav.librarycatalog.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ChildrenListModelTest {

    @Test
    fun `every theme but comics includes the books up to 5`() {
        for (theme in ChildrenThemeModel.entries - ChildrenThemeModel.COMIC) {
            assertTrue(ChildrenListModel.Theme(theme).includesUpTo5, "$theme")
        }
    }

    @Test
    fun `the comic list and the comics of a theme start at 6`() {
        assertFalse(ChildrenListModel.Theme(ChildrenThemeModel.COMIC).includesUpTo5)
        for (theme in ComicThemeModel.entries.filter { it.hasChildrenList }) {
            assertFalse(ChildrenListModel.Comics(theme).includesUpTo5, "$theme")
        }
    }

    @Test
    fun `only the erotic comics have no children's list`() {
        assertEquals(
            listOf(ComicThemeModel.EROTIC),
            ComicThemeModel.entries.filterNot { it.hasChildrenList },
        )
    }

    @Test
    fun `a children's list of erotic comics cannot be built`() {
        assertFailsWith<IllegalArgumentException> {
            ChildrenListModel.Comics(ComicThemeModel.EROTIC)
        }
    }
}
