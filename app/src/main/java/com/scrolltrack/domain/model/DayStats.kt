package com.scrolltrack.domain.model

data class DayStats(
    val epochDay: Long,
    val screenTimeMs: Long,
    val openings: Int,
    val scrollMeters: Double,
    val scrollCoverage: Double?,
    val usageMeasured: Boolean,
    val scrollServiceMs: Long,
) {
    val hasAnyData: Boolean
        get() = screenTimeMs > 0 || openings > 0 || scrollMeters > 0.0
}

data class AppDayStats(
    val packageName: String,
    val foregroundMs: Long,
    val openings: Int,
    val scrollMeters: Double,
)
