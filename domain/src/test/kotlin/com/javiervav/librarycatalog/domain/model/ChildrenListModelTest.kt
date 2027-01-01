package com.javiervav.librarycatalog.domain.model

import kotlin.test.Test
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
        for (theme in ComicThemeModel.entries) {
            assertFalse(ChildrenListModel.Comics(theme).includesUpTo5, "$theme")
        }
    }
}
