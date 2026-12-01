package com.scrolltrack.tracking.scroll

import org.junit.Assert.assertEquals
import org.junit.Test

class DistanceConverterTest {
    @Test
    fun oneInchOfPixelsIsOneInchInMeters() {
        assertEquals(0.0254, DistanceConverter.pixelsToMeters(160, 160f), 1e-9)
    }

    @Test
    fun calibrationScalesTheResult() {
        assertEquals(0.0508, DistanceConverter.pixelsToMeters(160, 160f, calibration = 2.0), 1e-9)
    }

    @Test
    fun invalidInputsGiveZero() {
        assertEquals(0.0, DistanceConverter.pixelsToMeters(100, 0f), 0.0)
        assertEquals(0.0, DistanceConverter.pixelsToMeters(0, 160f), 0.0)
        assertEquals(0.0, DistanceConverter.pixelsToMeters(-5, 160f), 0.0)
    }
}
