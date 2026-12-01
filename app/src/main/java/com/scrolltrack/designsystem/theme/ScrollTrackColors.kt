package com.scrolltrack.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class ScrollTrackColors(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val onSecondary: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val disabled: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val onError: Color,
    val outline: Color,
    val isDark: Boolean,
)
