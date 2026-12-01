package com.scrolltrack.data.repository

import com.scrolltrack.data.local.DailyAppStatsEntity
import com.scrolltrack.data.local.DailyTotalsRow
import com.scrolltrack.data.local.DayCoverageEntity
import com.scrolltrack.domain.model.AppDayStats
import com.scrolltrack.domain.model.DayStats
import com.scrolltrack.tracking.scroll.DistanceConverter

class DayStatsMapper(
    private val xdpi: Float,
    private val ydpi: Float,
    private val calibration: Double,
) {
    fun map(day: Long, totals: DailyTotalsRow?, coverage: DayCoverageEntity?): DayStats {
        val meters = if (totals == null) {
            0.0
        } else {
            DistanceConverter.pixelsToMeters(totals.scrollHorizontalPx, xdpi, calibration) +
                DistanceConverter.pixelsToMeters(totals.scrollVerticalPx, ydpi, calibration)
        }
        val attempted = (totals?.scrollMeasuredEvents ?: 0) + (totals?.scrollUnmeasuredEvents ?: 0)
        val scrollCoverage = if (attempted == 0) null else (totals!!.scrollMeasuredEvents.toDouble() / attempted)
        return DayStats(
            epochDay = day,
            screenTimeMs = totals?.foregroundMs ?: 0L,
            openings = totals?.openings ?: 0,
            scrollMeters = meters,
            scrollCoverage = scrollCoverage,
            usageMeasured = coverage?.usageMeasured ?: false,
            scrollServiceMs = coverage?.scrollServiceMs ?: 0L,
        )
    }

    fun range(
        from: Long,
        to: Long,
        totals: List<DailyTotalsRow>,
        coverage: List<DayCoverageEntity>,
    ): List<DayStats> {
        val totalsByDay = totals.associateBy { it.day }
        val coverageByDay = coverage.associateBy { it.day }
        return (from..to).map { day -> map(day, totalsByDay[day], coverageByDay[day]) }
    }

    fun app(entity: DailyAppStatsEntity): AppDayStats = AppDayStats(
        packageName = entity.packageName,
        foregroundMs = entity.foregroundMs,
        openings = entity.openings,
        scrollMeters = DistanceConverter.pixelsToMeters(entity.scrollHorizontalPx, xdpi, calibration) +
            DistanceConverter.pixelsToMeters(entity.scrollVerticalPx, ydpi, calibration),
    )
}
