package com.javiervav.librarycatalog.presentation.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Fixed palette from docs/design/visual-criteria.md, section 1 (no dynamic color).
// The page background is the surface role, so background mirrors surface.

internal val LightColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF0061A4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD1E4FF),
    onPrimaryContainer = Color(0xFF001D36),
    surface = Color(0xFFFFFFFF),
    background = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1C1E),
    onBackground = Color(0xFF1A1C1E),
    onSurfaceVariant = Color(0xFF42474E),
    surfaceContainer = Color(0xFFEBEFF5),
    surfaceContainerHigh = Color(0xFFE4E8EF),
    outline = Color(0xFF73777F),
    error = Color(0xFFBA1A1A),
)

internal val DarkColorScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFF9FCAFF),
    onPrimary = Color(0xFF003258),
    primaryContainer = Color(0xFF00497D),
    onPrimaryContainer = Color(0xFFD1E4FF),
    surface = Color(0xFF111418),
    background = Color(0xFF111418),
    onSurface = Color(0xFFE1E2E8),
    onBackground = Color(0xFFE1E2E8),
    onSurfaceVariant = Color(0xFFC2C7CF),
    surfaceContainer = Color(0xFF1C2025),
    surfaceContainerHigh = Color(0xFF272A30),
    outline = Color(0xFF8C9199),
    error = Color(0xFFFFB4AB),
)
