package com.javiervav.librarycatalog.presentation.common

import com.javiervav.librarycatalog.domain.model.ChildrenThemeModel
import com.javiervav.librarycatalog.presentation.R
import kotlin.test.Test
import kotlin.test.assertEquals

class ChildrenThemeUIMapperTest {
    @Test
    fun `keeps the twelve tiles in the order of the design, without repeating any`() {
        val expected = listOf(
            R.string.children_theme_stories to R.drawable.ic_menu_book,
            R.string.children_theme_animals to R.drawable.ic_pets,
            R.string.children_theme_adventure to R.drawable.ic_hiking,
            R.string.children_theme_fantasy to R.drawable.ic_castle,
            R.string.children_theme_humor to R.drawable.ic_sentiment_very_satisfied,
            R.string.children_theme_mystery to R.drawable.ic_fingerprint,
            R.string.children_theme_scary to R.drawable.ic_skull,
            R.string.children_theme_real_life to R.drawable.ic_home,
            R.string.children_theme_world_around_me to R.drawable.ic_public,
            R.string.children_theme_poetry_and_songs to R.drawable.ic_music_note,
            R.string.children_theme_surprise_books to R.drawable.ic_redeem,
            R.string.children_theme_comic to R.drawable.ic_comic_bubble,
        )

        assertEquals(expected, ChildrenThemeUIModel.entries.map { it.labelRes to it.iconRes })
        assertEquals(12, expected.map { it.first }.toSet().size)
        assertEquals(12, expected.map { it.second }.toSet().size)
    }

    /** Also catches two constants that trade their tiles, which keeps the order and the names. */
    @Test
    fun `each label lists its own theme`() {
        val expected = mapOf(
            R.string.children_theme_stories to ChildrenThemeModel.STORIES,
            R.string.children_theme_animals to ChildrenThemeModel.ANIMALS,
            R.string.children_theme_adventure to ChildrenThemeModel.ADVENTURE,
            R.string.children_theme_fantasy to ChildrenThemeModel.FANTASY,
            R.string.children_theme_humor to ChildrenThemeModel.HUMOR,
            R.string.children_theme_mystery to ChildrenThemeModel.MYSTERY,
            R.string.children_theme_scary to ChildrenThemeModel.SCARY,
            R.string.children_theme_real_life to ChildrenThemeModel.REAL_LIFE,
            R.string.children_theme_world_around_me to ChildrenThemeModel.WORLD_AROUND_ME,
            R.string.children_theme_poetry_and_songs to ChildrenThemeModel.POETRY_AND_SONGS,
            R.string.children_theme_surprise_books to ChildrenThemeModel.SURPRISE_BOOKS,
            R.string.children_theme_comic to ChildrenThemeModel.COMIC,
        )

        assertEquals(expected, ChildrenThemeUIModel.entries.associate { it.labelRes to it.toModel() })
    }

    @Test
    fun `maps every tile to its own domain theme`() {
        val themes = ChildrenThemeUIModel.entries.map { it.toModel() }

        assertEquals(12, themes.toSet().size)
        assertEquals(ChildrenThemeModel.entries.toSet(), themes.toSet())
        ChildrenThemeUIModel.entries.forEach { assertEquals(it.name, it.toModel().name) }
    }

    @Test
    fun `a theme that matches a comic one has its icon`() {
        val pairs = listOf(
            ChildrenThemeUIModel.ADVENTURE to ComicThemeUIModel.ADVENTURE,
            ChildrenThemeUIModel.FANTASY to ComicThemeUIModel.FANTASY,
            ChildrenThemeUIModel.HUMOR to ComicThemeUIModel.HUMOR,
            ChildrenThemeUIModel.MYSTERY to ComicThemeUIModel.MYSTERY,
            ChildrenThemeUIModel.SCARY to ComicThemeUIModel.HORROR,
        )

        pairs.forEach { (children, comic) -> assertEquals(comic.iconRes, children.iconRes, "$children") }
    }
}
