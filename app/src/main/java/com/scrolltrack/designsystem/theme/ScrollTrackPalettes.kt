package com.scrolltrack.designsystem.theme

import androidx.compose.ui.graphics.Color

object ScrollTrackPalettes {
    val Charcoal = ScrollTrackColors(
        background = Color(0xFF282C34),
        surface = Color(0xFF333842),
        surfaceElevated = Color(0xFF3B4048),
        textPrimary = Color(0xFFE6E6E6),
        textSecondary = Color(0xFFABB2BF),
        primary = Color(0xFF61AFEF),
        onPrimary = Color(0xFF282C34),
        secondary = Color(0xFFC678DD),
        onSecondary = Color(0xFF282C34),
        tertiary = Color(0xFFE5C07B),
        onTertiary = Color(0xFF282C34),
        disabled = Color(0xFF5C6370),
        success = Color(0xFF98C379),
        warning = Color(0xFFE5C07B),
        error = Color(0xFFF08A93),
        onError = Color(0xFF282C34),
        outline = Color(0xFF7A8294),
        isDark = true,
    )

    fun forTheme(id: ThemeId): ScrollTrackColors = when (id) {
        ThemeId.Charcoal -> Charcoal
    }
}
