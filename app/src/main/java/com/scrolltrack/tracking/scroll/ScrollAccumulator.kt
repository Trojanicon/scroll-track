package com.scrolltrack.tracking.scroll

data class PendingScroll(
    val day: Long,
    val packageName: String,
    val horizontalPx: Long,
    val verticalPx: Long,
    val measured: Int,
    val unmeasured: Int,
)

class ScrollAccumulator {
    private class Entry {
        var horizontalPx = 0L
        var verticalPx = 0L
        var measured = 0
        var unmeasured = 0
    }

    private val entries = LinkedHashMap<Pair<Long, String>, Entry>()

    fun add(day: Long, packageName: String, measurement: ScrollMeasurement) {
        when (measurement) {
            is ScrollMeasurement.Measured -> {
                val entry = entries.getOrPut(day to packageName) { Entry() }
                entry.horizontalPx += measurement.horizontalPx
                entry.verticalPx += measurement.verticalPx
                entry.measured++
            }
            ScrollMeasurement.Unmeasured -> entries.getOrPut(day to packageName) { Entry() }.unmeasured++
            ScrollMeasurement.NoMovement, is ScrollMeasurement.ExcludedJump -> Unit
        }
    }

    fun drain(): List<PendingScroll> {
        val result = entries.map { (key, e) ->
            PendingScroll(key.first, key.second, e.horizontalPx, e.verticalPx, e.measured, e.unmeasured)
        }
        entries.clear()
        return result
    }
}
