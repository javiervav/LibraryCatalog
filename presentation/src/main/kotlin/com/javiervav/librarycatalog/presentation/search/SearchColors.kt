package com.javiervav.librarycatalog.presentation.search

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

// Colours that are not Material 3 roles: availability green (visual-criteria.md, "Disponibilidad")
// and skeleton tones (visual-criteria.md, section 5). Provisional values from the design.

@Composable
@ReadOnlyComposable
internal fun availableColor(): Color = if (isSystemInDarkTheme()) Color(0xFF7FDA8E) else Color(0xFF1B6D2F)

@Composable
@ReadOnlyComposable
internal fun skeletonColor(): Color = if (isSystemInDarkTheme()) Color(0xFF2C323A) else Color(0xFFD6DCE6)

@Composable
@ReadOnlyComposable
internal fun skeletonHighlightColor(): Color =
    if (isSystemInDarkTheme()) Color(0xFF383F48) else Color(0xFFE3E8EF)

// Disabled state of the search button (visual-criteria.md, section 5; mockup --disabled-bg/--disabled-fg).
@Composable
@ReadOnlyComposable
internal fun disabledContainerColor(): Color =
    if (isSystemInDarkTheme()) Color(0xFF2F343A) else Color(0xFFDDE1E8)

@Composable
@ReadOnlyComposable
internal fun disabledContentColor(): Color =
    if (isSystemInDarkTheme()) Color(0xFF6F757D) else Color(0xFF8B9199)
