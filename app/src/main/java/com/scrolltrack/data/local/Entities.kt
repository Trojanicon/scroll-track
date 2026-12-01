package com.scrolltrack.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "daily_app_stats",
    primaryKeys = ["day", "packageName"],
    indices = [Index("day")],
)
data class DailyAppStatsEntity(
    val day: Long,
    val packageName: String,
    val foregroundMs: Long = 0,
    val openings: Int = 0,
    val scrollHorizontalPx: Long = 0,
    val scrollVerticalPx: Long = 0,
    val scrollMeasuredEvents: Int = 0,
    val scrollUnmeasuredEvents: Int = 0,
)

@Entity(tableName = "day_coverage")
data class DayCoverageEntity(
    @PrimaryKey val day: Long,
    val usageMeasured: Boolean = false,
    val scrollServiceMs: Long = 0,
)

data class DailyTotalsRow(
    val day: Long,
    val foregroundMs: Long,
    val openings: Int,
    val scrollHorizontalPx: Long,
    val scrollVerticalPx: Long,
    val scrollMeasuredEvents: Int,
    val scrollUnmeasuredEvents: Int,
)
