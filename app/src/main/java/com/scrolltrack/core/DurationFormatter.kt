package com.scrolltrack.core

object DurationFormatter {
    private const val MS_PER_MINUTE = 60_000L

    fun format(durationMs: Long): String {
        if (durationMs <= 0L) return "0 min"
        if (durationMs < MS_PER_MINUTE) return "Less than 1 min"
        val totalMinutes = durationMs / MS_PER_MINUTE
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return if (hours == 0L) "$minutes min" else "$hours h ${minutes.toString().padStart(2, '0')} min"
    }
}
