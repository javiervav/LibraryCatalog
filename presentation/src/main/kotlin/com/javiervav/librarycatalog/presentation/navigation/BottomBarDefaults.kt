package com.javiervav.librarycatalog.presentation.navigation

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min

/**
 * Bottom bar measurements (ADR-045). These values are option 3 of the approved design,
 * confirmed by the user after trying it on a device. Changing the bar's size only needs
 * changes in this file.
 */

/** Minimum bar height, without the system bar inset. It grows with large fonts. */
internal val BottomBarHeight: Dp = 64.dp

/** Whether each tab shows its label under the icon. */
internal const val BottomBarShowLabels: Boolean = true

/** Label size, in sp so it scales with the user font size, up to [BottomBarMaxFontScale]. */
internal val BottomBarLabelSize: TextUnit = 11.sp

/**
 * Largest font scale the bar follows (ADR-073): with five slots, a longer label would not fit.
 * The rest of the app follows the font size of the system.
 */
internal const val BottomBarMaxFontScale: Float = 1.2f

/** The font scale of the bar for the one of the system. */
internal fun cappedFontScale(systemFontScale: Float): Float =
    min(systemFontScale, BottomBarMaxFontScale)

/** Size of the pill behind the selected icon. */
internal val BottomBarIndicatorSize: DpSize = DpSize(width = 56.dp, height = 28.dp)

/** Size of the central member card button (ADR-044, ADR-045). */
internal val BottomBarCenterButtonSize: Dp = 48.dp
