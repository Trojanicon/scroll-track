package com.scrolltrack.tracking.scroll

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScrollAccumulatorTest {
    private val measured = ScrollMeasurement.Measured(10, 100, MeasurementSource.ReportedDelta)

    @Test
    fun measuredEventsAreSummedPerDayAndPackage() {
        val acc = ScrollAccumulator()
        acc.add(5, "a", measured)
        acc.add(5, "a", measured)
        acc.add(5, "b", measured)
        val drained = acc.drain().associateBy { it.packageName }
        assertEquals(20L, drained.getValue("a").horizontalPx)
        assertEquals(200L, drained.getValue("a").verticalPx)
        assertEquals(2, drained.getValue("a").measured)
        assertEquals(1, drained.getValue("b").measured)
    }

    @Test
    fun unmeasuredEventsAreCountedWithoutDistance() {
        val acc = ScrollAccumulator()
        acc.add(5, "a", ScrollMeasurement.Unmeasured)
        val entry = acc.drain().single()
        assertEquals(1, entry.unmeasured)
        assertEquals(0L, entry.verticalPx)
    }

    @Test
    fun noMovementAndJumpsAreIgnored() {
        val acc = ScrollAccumulator()
        acc.add(5, "a", ScrollMeasurement.NoMovement)
        acc.add(5, "a", ScrollMeasurement.ExcludedJump(9000))
        assertTrue(acc.drain().isEmpty())
    }

    @Test
    fun differentDaysStaySeparate() {
        val acc = ScrollAccumulator()
        acc.add(5, "a", measured)
        acc.add(6, "a", measured)
        assertEquals(2, acc.drain().size)
    }

    @Test
    fun drainClearsTheBuffer() {
        val acc = ScrollAccumulator()
        acc.add(5, "a", measured)
        acc.drain()
        assertTrue(acc.drain().isEmpty())
    }
}
