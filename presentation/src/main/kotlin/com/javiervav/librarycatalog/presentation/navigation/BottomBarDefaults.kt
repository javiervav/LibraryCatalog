package com.javiervav.librarycatalog.presentation.navigation

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Bottom bar measurements (ADR-045). These values are PROVISIONAL (option 3 of the approved
 * design); the user may switch to option 1 (56.dp, no labels, 64 x 32 indicator) by changing
 * only this file.
 */

/** Minimum bar height, without the system bar inset. It grows with large fonts. */
internal val BottomBarHeight: Dp = 64.dp

/** Whether each tab shows its label under the icon. */
internal const val BottomBarShowLabels: Boolean = true

/** Label size, in sp so it scales with the user font size. */
internal val BottomBarLabelSize: TextUnit = 11.sp

/** Size of the pill behind the selected icon. */
internal val BottomBarIndicatorSize: DpSize = DpSize(width = 56.dp, height = 28.dp)

/** Size of the central button (used from M13; defined here so all measures live in one file). */
internal val BottomBarCenterButtonSize: Dp = 48.dp
