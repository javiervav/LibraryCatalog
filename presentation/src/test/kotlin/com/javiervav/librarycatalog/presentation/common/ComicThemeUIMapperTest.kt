package com.javiervav.librarycatalog.presentation.common

import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import com.javiervav.librarycatalog.presentation.R
import kotlin.test.Test
import kotlin.test.assertEquals

class ComicThemeUIMapperTest {
    @Test
    fun `keeps the tiles in the order of the design`() {
        val expected = listOf(
            R.string.explore_theme_adventure to R.drawable.ic_hiking,
            R.string.explore_theme_fantasy to R.drawable.ic_castle,
            R.string.explore_theme_science_fiction to R.drawable.ic_rocket_launch,
            R.string.explore_theme_horror to R.drawable.ic_skull,
            R.string.explore_theme_mystery to R.drawable.ic_fingerprint,
            R.string.explore_theme_humor to R.drawable.ic_sentiment_very_satisfied,
            R.string.explore_theme_historical to R.drawable.ic_history_edu,
            R.string.explore_theme_biographical to R.drawable.ic_person,
            R.string.explore_theme_everyday_life to R.drawable.ic_local_cafe,
            R.string.explore_theme_social_political to R.drawable.ic_campaign,
            R.string.explore_theme_superhero to R.drawable.ic_bolt,
            R.string.explore_theme_manga to R.drawable.ic_auto_stories,
            R.string.explore_theme_romance to R.drawable.ic_local_florist,
            R.string.explore_theme_erotic to R.drawable.ic_local_fire_department,
        )

        assertEquals(expected, ComicThemeUIModel.entries.map { it.labelRes to it.iconRes })
        assertEquals(14, expected.map { it.first }.toSet().size)
        assertEquals(14, expected.map { it.second }.toSet().size)
    }

    /** Also catches two constants that trade their tiles, which keeps the order and the names. */
    @Test
    fun `each label searches its own theme`() {
        val expected = mapOf(
            R.string.explore_theme_adventure to ComicThemeModel.ADVENTURE,
            R.string.explore_theme_fantasy to ComicThemeModel.FANTASY,
            R.string.explore_theme_science_fiction to ComicThemeModel.SCIENCE_FICTION,
            R.string.explore_theme_horror to ComicThemeModel.HORROR,
            R.string.explore_theme_mystery to ComicThemeModel.MYSTERY,
            R.string.explore_theme_humor to ComicThemeModel.HUMOR,
            R.string.explore_theme_historical to ComicThemeModel.HISTORICAL,
            R.string.explore_theme_biographical to ComicThemeModel.BIOGRAPHICAL,
            R.string.explore_theme_everyday_life to ComicThemeModel.EVERYDAY_LIFE,
            R.string.explore_theme_social_political to ComicThemeModel.SOCIAL_POLITICAL,
            R.string.explore_theme_superhero to ComicThemeModel.SUPERHERO,
            R.string.explore_theme_manga to ComicThemeModel.MANGA,
            R.string.explore_theme_romance to ComicThemeModel.ROMANCE,
            R.string.explore_theme_erotic to ComicThemeModel.EROTIC,
        )

        assertEquals(expected, ComicThemeUIModel.entries.associate { it.labelRes to it.toModel() })
    }

    @Test
    fun `maps every tile to its own domain theme`() {
        val themes = ComicThemeUIModel.entries.map { it.toModel() }

        assertEquals(14, themes.toSet().size)
        assertEquals(ComicThemeModel.entries.toSet(), themes.toSet())
        ComicThemeUIModel.entries.forEach { assertEquals(it.name, it.toModel().name) }
    }

    @Test
    fun `maps every theme to its tile and back`() {
        ComicThemeUIModel.entries.forEach { assertEquals(it, it.toModel().toUIModel()) }
        ComicThemeModel.entries.forEach { assertEquals(it, it.toUIModel().toModel()) }
    }
}
