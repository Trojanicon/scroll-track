package com.scrolltrack.core

import org.junit.Assert.assertEquals
import org.junit.Test

class DistanceFormatterTest {
    @Test
    fun smallDistancesAreMeters() {
        assertEquals("0 m", DistanceFormatter.format(0.4))
        assertEquals("about 3 m", DistanceFormatter.format(3.2))
        assertEquals("about 780 m", DistanceFormatter.format(783.0))
    }

    @Test
    fun largeDistancesAreKilometers() {
        assertEquals("about 2.4 km", DistanceFormatter.format(2_400.0))
        assertEquals("about 14.8 km", DistanceFormatter.format(14_800.0))
    }
}
