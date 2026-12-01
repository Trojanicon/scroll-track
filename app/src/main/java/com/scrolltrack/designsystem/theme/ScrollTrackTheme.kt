package com.scrolltrack.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LocalScrollTrackColors = staticCompositionLocalOf<ScrollTrackColors> {
    error("ScrollTrackColors not provided")
}

private val LocalScrollTrackSpacing = staticCompositionLocalOf { ScrollTrackSpacing() }

object ScrollTrackTheme {
    val colors: ScrollTrackColors
        @Composable
        @ReadOnlyComposable
        get() = LocalScrollTrackColors.current

    val spacing: ScrollTrackSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalScrollTrackSpacing.current
}

@Composable
fun ScrollTrackTheme(
    themeId: ThemeId = ThemeId.Charcoal,
    content: @Composable () -> Unit,
) {
    val colors = ScrollTrackPalettes.forTheme(themeId)
    CompositionLocalProvider(
        LocalScrollTrackColors provides colors,
        LocalScrollTrackSpacing provides ScrollTrackSpacing(),
    ) {
        MaterialTheme(
            colorScheme = colors.toMaterialColorScheme(),
            typography = ScrollTrackTypography,
            shapes = ScrollTrackShapes,
            content = content,
        )
    }
}

internal fun ScrollTrackColors.toMaterialColorScheme(): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = surfaceElevated,
        onPrimaryContainer = primary,
        inversePrimary = primary,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = surfaceElevated,
        onSecondaryContainer = textPrimary,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = surfaceElevated,
        onTertiaryContainer = tertiary,
        background = background,
        onBackground = textPrimary,
        surface = surface,
        onSurface = textPrimary,
        surfaceVariant = surfaceElevated,
        onSurfaceVariant = textSecondary,
        surfaceTint = Color.Transparent,
        inverseSurface = textPrimary,
        inverseOnSurface = background,
        error = error,
        onError = onError,
        errorContainer = surfaceElevated,
        onErrorContainer = error,
        outline = outline,
        outlineVariant = surfaceElevated,
        surfaceDim = background,
        surfaceBright = surfaceElevated,
        surfaceContainerLowest = background,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = surfaceElevated,
        surfaceContainerHighest = surfaceElevated,
    )
}
