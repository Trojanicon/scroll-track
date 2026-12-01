package com.scrolltrack.core

import org.junit.Assert.assertEquals
import org.junit.Test

class DurationFormatterTest {
    @Test
    fun zeroAndNegativeShowZeroMinutes() {
        assertEquals("0 min", DurationFormatter.format(0))
        assertEquals("0 min", DurationFormatter.format(-5))
    }

    @Test
    fun underAMinuteIsLabelled() {
        assertEquals("Less than 1 min", DurationFormatter.format(30_000))
    }

    @Test
    fun minutesAndHoursAreFormatted() {
        assertEquals("1 min", DurationFormatter.format(60_000))
        assertEquals("59 min", DurationFormatter.format(59 * 60_000L))
        assertEquals("1 h 00 min", DurationFormatter.format(3_600_000))
        assertEquals("2 h 24 min", DurationFormatter.format(8_640_000))
        assertEquals("2 h 05 min", DurationFormatter.format(2 * 3_600_000L + 5 * 60_000L))
    }
}
