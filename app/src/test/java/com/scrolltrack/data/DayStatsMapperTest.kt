package com.scrolltrack.data

import com.scrolltrack.data.local.DailyTotalsRow
import com.scrolltrack.data.local.DayCoverageEntity
import com.scrolltrack.data.repository.DayStatsMapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DayStatsMapperTest {
    private val mapper = DayStatsMapper(160f, 160f, 1.0)

    private fun row(day: Long, v: Long = 160, h: Long = 0, measured: Int = 3, unmeasured: Int = 1) =
        DailyTotalsRow(day, 60_000, 2, h, v, measured, unmeasured)

    @Test
    fun pixelsAreConvertedToMeters() {
        val stats = mapper.map(5, row(5), null)
        assertEquals(0.0254, stats.scrollMeters, 1e-9)
    }

    @Test
    fun calibrationScalesDistance() {
        val stats = DayStatsMapper(160f, 160f, 2.0).map(5, row(5), null)
        assertEquals(0.0508, stats.scrollMeters, 1e-9)
    }

    @Test
    fun coverageIsMeasuredOverAttempted() {
        val stats = mapper.map(5, row(5, measured = 3, unmeasured = 1), null)
        assertEquals(0.75, stats.scrollCoverage!!, 1e-9)
    }

    @Test
    fun noEventsGivesNoCoverageAndNoData() {
        val stats = mapper.map(5, null, null)
        assertNull(stats.scrollCoverage)
        assertFalse(stats.hasAnyData)
        assertFalse(stats.usageMeasured)
    }

    @Test
    fun coverageFlagsAreCarriedOver() {
        val stats = mapper.map(5, null, DayCoverageEntity(5, usageMeasured = true, scrollServiceMs = 5_000))
        assertTrue(stats.usageMeasured)
        assertEquals(5_000L, stats.scrollServiceMs)
    }

    @Test
    fun rangeFillsMissingDays() {
        val range = mapper.range(3, 6, listOf(row(4), row(6)), emptyList())
        assertEquals(listOf(3L, 4L, 5L, 6L), range.map { it.epochDay })
        assertFalse(range[0].hasAnyData)
        assertTrue(range[1].hasAnyData)
        assertFalse(range[2].hasAnyData)
    }
}
