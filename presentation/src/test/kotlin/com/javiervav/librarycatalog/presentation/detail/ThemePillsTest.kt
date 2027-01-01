package com.javiervav.librarycatalog.presentation.detail

import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.ChildrenThemeUIModel
import com.javiervav.librarycatalog.presentation.common.ComicThemeUIModel
import com.javiervav.librarycatalog.presentation.common.ThemeTargetUIModel
import kotlin.test.Test
import kotlin.test.assertEquals

class ThemePillsTest {
    @Test
    fun `a pill is read by what it opens`() {
        assertEquals(
            R.string.detail_theme_description,
            ThemeTargetUIModel.Comics(ComicThemeUIModel.HORROR).descriptionRes(),
        )
        assertEquals(
            R.string.detail_theme_description_children,
            ThemeTargetUIModel.Children(ChildrenThemeUIModel.ANIMALS).descriptionRes(),
        )
        assertEquals(
            R.string.detail_theme_description_children_comics,
            ThemeTargetUIModel.ChildrenComics(ComicThemeUIModel.HORROR).descriptionRes(),
        )
    }
}
