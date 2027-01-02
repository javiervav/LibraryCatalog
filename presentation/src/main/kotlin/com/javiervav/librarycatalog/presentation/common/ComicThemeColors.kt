package com.javiervav.librarycatalog.presentation.common

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

// The only place with the colours of the themes, of comics and for children, used only by Explore and
// the theme pills of the book detail (design explorar.md, colour variant A, explorar-infantil.md,
// section 3, and ficha-tematicas.md, style E2; values in visual-criteria.md, section 1). They are
// decorative, with no green or red, which mean availability.

/** One of the eight tones: the icon colour and the soft background of the pill, light and dark. */
private class ThemeTone(
    val light: Color,
    val dark: Color,
    val softLight: Color,
    val softDark: Color,
)

private val Blue = ThemeTone(
    light = Color(0xFF0B57A4),
    dark = Color(0xFF9FCAFF),
    softLight = Color(0xFFDCEBFF),
    softDark = Color(0xFF16324F),
)
private val Indigo = ThemeTone(
    light = Color(0xFF3F4AA8),
    dark = Color(0xFFBDC2FF),
    softLight = Color(0xFFE3E5FF),
    softDark = Color(0xFF2A2F5C),
)
private val Violet = ThemeTone(
    light = Color(0xFF6B3FA0),
    dark = Color(0xFFD7BAFF),
    softLight = Color(0xFFEFE3FF),
    softDark = Color(0xFF3D2A57),
)
private val Magenta = ThemeTone(
    light = Color(0xFF97267A),
    dark = Color(0xFFFFACE0),
    softLight = Color(0xFFFFE0F2),
    softDark = Color(0xFF52213F),
)
private val Orange = ThemeTone(
    light = Color(0xFF8F4600),
    dark = Color(0xFFFFB876),
    softLight = Color(0xFFFFE6CC),
    softDark = Color(0xFF4A2D12),
)
private val Ochre = ThemeTone(
    light = Color(0xFF705500),
    dark = Color(0xFFE5C54A),
    softLight = Color(0xFFF8EDB8),
    softDark = Color(0xFF3C3310),
)
private val Cyan = ThemeTone(
    light = Color(0xFF00627A),
    dark = Color(0xFF7FD3EC),
    softLight = Color(0xFFD2F1FA),
    softDark = Color(0xFF0F3842),
)
private val Slate = ThemeTone(
    light = Color(0xFF4A5568),
    dark = Color(0xFFC2CADB),
    softLight = Color(0xFFE4E8F0),
    softDark = Color(0xFF333A47),
)

private val ComicThemeUIModel.tone: ThemeTone
    get() = when (this) {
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

/** A theme that matches a comic one has its tone. */
private val ChildrenThemeUIModel.tone: ThemeTone
    get() = when (this) {
        ChildrenThemeUIModel.STORIES, ChildrenThemeUIModel.WORLD_AROUND_ME -> Blue
        ChildrenThemeUIModel.MYSTERY -> Indigo
        ChildrenThemeUIModel.FANTASY, ChildrenThemeUIModel.COMIC -> Violet
        ChildrenThemeUIModel.POETRY_AND_SONGS -> Magenta
        ChildrenThemeUIModel.ADVENTURE, ChildrenThemeUIModel.SURPRISE_BOOKS -> Orange
        ChildrenThemeUIModel.ANIMALS, ChildrenThemeUIModel.HUMOR -> Ochre
        ChildrenThemeUIModel.REAL_LIFE -> Cyan
        ChildrenThemeUIModel.SCARY -> Slate
    }

/**
 * Colour of the icon, in the tile of Explore and in the pill of the book detail, for the light or
 * dark theme of the system.
 */
@Composable
@ReadOnlyComposable
internal fun ComicThemeUIModel.iconColor(): Color =
    if (isSystemInDarkTheme()) tone.dark else tone.light

/**
 * Colour of the icon of a children's theme, in the tile of Explore and in the pill of the book
 * detail, for the light or dark theme of the system.
 */
@Composable
@ReadOnlyComposable
internal fun ChildrenThemeUIModel.iconColor(): Color =
    if (isSystemInDarkTheme()) tone.dark else tone.light

/** Soft background of the pill, for the light or dark theme of the system. */
@Composable
@ReadOnlyComposable
internal fun ComicThemeUIModel.softColor(): Color =
    if (isSystemInDarkTheme()) tone.softDark else tone.softLight

/** Soft background of the pill of a children's theme, for the light or dark theme of the system. */
@Composable
@ReadOnlyComposable
internal fun ChildrenThemeUIModel.softColor(): Color =
    if (isSystemInDarkTheme()) tone.softDark else tone.softLight
