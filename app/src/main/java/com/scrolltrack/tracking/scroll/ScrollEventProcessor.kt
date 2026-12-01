package com.scrolltrack.tracking.scroll

import kotlin.math.abs

class ScrollEventProcessor(
    private val maxPlausiblePx: Int,
    private val baselineWindowMs: Long = DEFAULT_BASELINE_WINDOW_MS,
) {
    private data class Baseline(val x: Int, val y: Int, val timeMs: Long)

    private val baselines = HashMap<String, Baseline>()

    fun process(event: RawScrollEvent): ScrollMeasurement {
        val key = event.packageName + "/" + event.className
        val previous = baselines[key]
        baselines[key] = Baseline(event.scrollX, event.scrollY, event.eventTimeMs)
        pruneBaselines(event.eventTimeMs)

        if (event.deltaX != 0 || event.deltaY != 0) {
            return classify(abs(event.deltaX), abs(event.deltaY), MeasurementSource.ReportedDelta)
        }
        if (previous == null || event.eventTimeMs - previous.timeMs > baselineWindowMs) {
            return ScrollMeasurement.Unmeasured
        }
        val dx = abs(event.scrollX - previous.x)
        val dy = abs(event.scrollY - previous.y)
        if (dx == 0 && dy == 0) return ScrollMeasurement.NoMovement
        return classify(dx, dy, MeasurementSource.PositionDifference)
    }

    private fun classify(dx: Int, dy: Int, source: MeasurementSource): ScrollMeasurement =
        if (dx + dy > maxPlausiblePx) {
            ScrollMeasurement.ExcludedJump(dx + dy)
        } else {
            ScrollMeasurement.Measured(dx, dy, source)
        }

    private fun pruneBaselines(nowMs: Long) {
        if (baselines.size <= MAX_BASELINES) return
        baselines.values.removeAll { nowMs - it.timeMs > baselineWindowMs }
        if (baselines.size > MAX_BASELINES) baselines.clear()
    }

    private companion object {
        const val DEFAULT_BASELINE_WINDOW_MS = 2000L
        const val MAX_BASELINES = 128
    }
}
