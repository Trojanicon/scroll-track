package com.scrolltrack.designsystem.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CharcoalPaletteTest {
    private val c = ScrollTrackPalettes.Charcoal

    @Test
    fun specifiedColorsMatchBrief() {
        assertEquals(Color(0xFF282C34), c.background)
        assertEquals(Color(0xFF333842), c.surface)
        assertEquals(Color(0xFFE6E6E6), c.textPrimary)
        assertEquals(Color(0xFFABB2BF), c.textSecondary)
        assertEquals(Color(0xFF61AFEF), c.primary)
        assertEquals(Color(0xFFC678DD), c.secondary)
        assertEquals(Color(0xFFE5C07B), c.tertiary)
        assertEquals(Color(0xFF5C6370), c.disabled)
    }

    @Test
    fun primaryTextMeetsAaaOnBackgroundAndSurfaces() {
        assertTrue(ContrastChecker.ratio(c.textPrimary, c.background) >= 7.0)
        assertTrue(ContrastChecker.ratio(c.textPrimary, c.surface) >= 7.0)
        assertTrue(ContrastChecker.ratio(c.textPrimary, c.surfaceElevated) >= 7.0)
    }

    @Test
    fun secondaryTextMeetsAaOnAllSurfaces() {
        assertTrue(ContrastChecker.ratio(c.textSecondary, c.background) >= 4.5)
        assertTrue(ContrastChecker.ratio(c.textSecondary, c.surface) >= 4.5)
        assertTrue(ContrastChecker.ratio(c.textSecondary, c.surfaceElevated) >= 4.5)
    }

    @Test
    fun contentOnAccentFillsMeetsAa() {
        assertTrue(ContrastChecker.ratio(c.onPrimary, c.primary) >= 4.5)
        assertTrue(ContrastChecker.ratio(c.onSecondary, c.secondary) >= 4.5)
        assertTrue(ContrastChecker.ratio(c.onTertiary, c.tertiary) >= 4.5)
    }

    @Test
    fun semanticColorsMeetAaOnBackgroundAndSurface() {
        listOf(c.success, c.warning, c.error).forEach { color ->
            assertTrue(ContrastChecker.ratio(color, c.background) >= 4.5)
            assertTrue(ContrastChecker.ratio(color, c.surface) >= 4.5)
        }
    }

    @Test
    fun outlineMeetsNonTextContrast() {
        assertTrue(ContrastChecker.ratio(c.outline, c.background) >= 3.0)
        assertTrue(ContrastChecker.ratio(c.outline, c.surface) >= 3.0)
    }

    @Test
    fun checkerReturnsKnownValues() {
        assertEquals(21.0, ContrastChecker.ratio(Color.Black, Color.White), 0.01)
        assertEquals(1.0, ContrastChecker.ratio(c.primary, c.primary), 0.0001)
    }
}
