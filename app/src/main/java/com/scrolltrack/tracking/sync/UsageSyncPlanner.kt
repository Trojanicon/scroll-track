package com.scrolltrack.tracking.sync

import java.time.LocalDate
import java.time.ZoneId

data class DayWindow(val day: Long, val startMs: Long, val endMs: Long)

object UsageSyncPlanner {
    const val MAX_BACK_DAYS = 7L

    fun plan(
        todayEpochDay: Long,
        nowMs: Long,
        zone: ZoneId,
        lastSyncDay: Long?,
        clearedAtMs: Long,
    ): List<DayWindow> {
        val earliest = todayEpochDay - MAX_BACK_DAYS
        val firstDay = maxOf(lastSyncDay ?: earliest, earliest)
        return (firstDay..todayEpochDay).mapNotNull { day ->
            val start = maxOf(dayStartMs(day, zone), clearedAtMs)
            val end = if (day == todayEpochDay) nowMs else dayStartMs(day + 1, zone)
            if (end <= start) null else DayWindow(day, start, end)
        }
    }

    fun dayStartMs(epochDay: Long, zone: ZoneId): Long =
        LocalDate.ofEpochDay(epochDay).atStartOfDay(zone).toInstant().toEpochMilli()
}
