package com.scrolltrack.tracking.scroll

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScrollDiagnosticsAggregatorTest {
    private val measured = ScrollMeasurement.Measured(0, 160, MeasurementSource.ReportedDelta)

    @Test
    fun emptyAggregatorHasNoCoverage() {
        assertNull(ScrollDiagnosticsAggregator().snapshot().coverage)
    }

    @Test
    fun measuredEventsAddDistanceAndCoverage() {
        val aggregator = ScrollDiagnosticsAggregator()
        aggregator.record("app.a", measured, 160f, 160f)
        aggregator.record("app.a", ScrollMeasurement.Unmeasured, 160f, 160f)
        val snapshot = aggregator.snapshot()
        assertEquals(2, snapshot.eventsReceived)
        assertEquals(0.0254, snapshot.totalMeters, 1e-9)
        assertEquals(0.5, snapshot.coverage!!, 1e-9)
    }

    @Test
    fun noMovementAndJumpsDoNotAffectCoverage() {
        val aggregator = ScrollDiagnosticsAggregator()
        aggregator.record("app.a", measured, 160f, 160f)
        aggregator.record("app.a", ScrollMeasurement.NoMovement, 160f, 160f)
        aggregator.record("app.a", ScrollMeasurement.ExcludedJump(9000), 160f, 160f)
        val snapshot = aggregator.snapshot()
        assertEquals(1.0, snapshot.coverage!!, 1e-9)
        assertEquals(1, snapshot.excludedJumps)
        assertEquals(1, snapshot.noMovement)
    }

    @Test
    fun packagesAreSortedByEventCount() {
        val aggregator = ScrollDiagnosticsAggregator()
        aggregator.record("app.few", measured, 160f, 160f)
        repeat(3) { aggregator.record("app.many", measured, 160f, 160f) }
        assertEquals(listOf("app.many", "app.few"), aggregator.snapshot().packages.map { it.packageName })
    }

    @Test
    fun resetClearsEverything() {
        val aggregator = ScrollDiagnosticsAggregator()
        aggregator.record("app.a", measured, 160f, 160f)
        aggregator.reset()
        val snapshot = aggregator.snapshot()
        assertEquals(0, snapshot.eventsReceived)
        assertEquals(0.0, snapshot.totalMeters, 0.0)
        assertEquals(emptyList<PackageDiagnostics>(), snapshot.packages)
    }
}
