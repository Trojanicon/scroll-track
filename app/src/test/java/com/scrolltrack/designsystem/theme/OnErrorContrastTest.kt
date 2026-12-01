package com.scrolltrack.designsystem.theme

import org.junit.Assert.assertTrue
import org.junit.Test

class OnErrorContrastTest {
    @Test
    fun contentOnErrorFillMeetsAa() {
        val c = ScrollTrackPalettes.Charcoal
        assertTrue(ContrastChecker.ratio(c.onError, c.error) >= 4.5)
    }
}
