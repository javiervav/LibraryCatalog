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
