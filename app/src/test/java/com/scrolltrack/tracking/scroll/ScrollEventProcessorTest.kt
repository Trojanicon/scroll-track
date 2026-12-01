package com.scrolltrack.tracking.scroll

import org.junit.Assert.assertEquals
import org.junit.Test

class ScrollEventProcessorTest {
    private fun processor(maxPlausiblePx: Int = 10_000) = ScrollEventProcessor(maxPlausiblePx)

    private fun event(
        pkg: String = "app.a",
        cls: String = "View",
        time: Long = 0L,
        sx: Int = 0,
        sy: Int = 0,
        dx: Int = 0,
        dy: Int = 0,
    ) = RawScrollEvent(pkg, cls, time, sx, sy, dx, dy)

    @Test
    fun reportedDeltaIsUsedAsAbsoluteMagnitude() {
        val result = processor().process(event(dy = -120))
        assertEquals(ScrollMeasurement.Measured(0, 120, MeasurementSource.ReportedDelta), result)
    }

    @Test
    fun horizontalReportedDeltaIsMeasured() {
        val result = processor().process(event(dx = 80))
        assertEquals(ScrollMeasurement.Measured(80, 0, MeasurementSource.ReportedDelta), result)
    }

    @Test
    fun firstEventWithoutDeltaIsUnmeasured() {
        assertEquals(ScrollMeasurement.Unmeasured, processor().process(event(sy = 100)))
    }

    @Test
    fun positionDifferenceUsedWhenDeltaMissing() {
        val p = processor()
        p.process(event(time = 0, sy = 100))
        val result = p.process(event(time = 100, sy = 250))
        assertEquals(ScrollMeasurement.Measured(0, 150, MeasurementSource.PositionDifference), result)
    }

    @Test
    fun reportedDeltaUpdatesTheBaseline() {
        val p = processor()
        p.process(event(time = 0, sy = 500, dy = 50))
        val result = p.process(event(time = 100, sy = 540))
        assertEquals(ScrollMeasurement.Measured(0, 40, MeasurementSource.PositionDifference), result)
    }

    @Test
    fun staleBaselineIsNotUsed() {
        val p = processor()
        p.process(event(time = 0, sy = 100))
        assertEquals(ScrollMeasurement.Unmeasured, p.process(event(time = 5000, sy = 300)))
    }

    @Test
    fun unchangedPositionIsNoMovement() {
        val p = processor()
        p.process(event(time = 0, sy = 100))
        assertEquals(ScrollMeasurement.NoMovement, p.process(event(time = 100, sy = 100)))
    }

    @Test
    fun implausibleJumpIsExcluded() {
        val result = processor(maxPlausiblePx = 1000).process(event(dy = 5000))
        assertEquals(ScrollMeasurement.ExcludedJump(5000), result)
    }

    @Test
    fun differentViewsKeepSeparateBaselines() {
        val p = processor()
        p.process(event(cls = "A", time = 0, sy = 100))
        p.process(event(cls = "B", time = 50, sy = 900))
        val result = p.process(event(cls = "A", time = 100, sy = 130))
        assertEquals(ScrollMeasurement.Measured(0, 30, MeasurementSource.PositionDifference), result)
    }
}
