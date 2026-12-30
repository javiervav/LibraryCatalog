package com.javiervav.librarycatalog.presentation.common

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

// The only place with the colours of the comic themes, used only by Explore and the theme pills of
// the book detail (design explorar.md, colour variant A; values in visual-criteria.md, section 1).
// They are decorative, with no green or red, which mean availability.

/** Light and dark value of one of the eight icon tones. */
private class IconTone(val light: Color, val dark: Color)

private val Blue = IconTone(light = Color(0xFF0B57A4), dark = Color(0xFF9FCAFF))
private val Indigo = IconTone(light = Color(0xFF3F4AA8), dark = Color(0xFFBDC2FF))
private val Violet = IconTone(light = Color(0xFF6B3FA0), dark = Color(0xFFD7BAFF))
private val Magenta = IconTone(light = Color(0xFF97267A), dark = Color(0xFFFFACE0))
private val Orange = IconTone(light = Color(0xFF8F4600), dark = Color(0xFFFFB876))
private val Ochre = IconTone(light = Color(0xFF705500), dark = Color(0xFFE5C54A))
private val Cyan = IconTone(light = Color(0xFF00627A), dark = Color(0xFF7FD3EC))
private val Slate = IconTone(light = Color(0xFF4A5568), dark = Color(0xFFC2CADB))

/** Colour of the icon of the tile, for the light or dark theme of the system. */
@Composable
@ReadOnlyComposable
internal fun ComicThemeUIModel.iconColor(): Color {
    val tone = when (this) {
        ComicThemeUIModel.BIOGRAPHICAL, ComicThemeUIModel.SUPERHERO -> Blue
        ComicThemeUIModel.MYSTERY -> Indigo
        ComicThemeUIModel.FANTASY, ComicThemeUIModel.MANGA -> Violet
        ComicThemeUIModel.SOCIAL_POLITICAL, ComicThemeUIModel.ROMANCE -> Magenta
        ComicThemeUIModel.ADVENTURE, ComicThemeUIModel.HISTORICAL, ComicThemeUIModel.EROTIC ->
            Orange
        ComicThemeUIModel.HUMOR -> Ochre
        ComicThemeUIModel.SCIENCE_FICTION, ComicThemeUIModel.EVERYDAY_LIFE -> Cyan
        ComicThemeUIModel.HORROR -> Slate
    }
    return if (isSystemInDarkTheme()) tone.dark else tone.light
}
