package com.scrolltrack.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.scrolltrack.tracking.scroll.PendingScroll
import com.scrolltrack.tracking.usage.AppUsage
import kotlinx.coroutines.flow.Flow

@Dao
abstract class StatsDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertAppIgnore(entity: DailyAppStatsEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertCoverageIgnore(entity: DayCoverageEntity)

    @Query("UPDATE daily_app_stats SET foregroundMs = 0, openings = 0 WHERE day = :day")
    abstract suspend fun resetUsage(day: Long)

    @Query(
        "UPDATE daily_app_stats SET foregroundMs = :foregroundMs, openings = :openings " +
            "WHERE day = :day AND packageName = :packageName",
    )
    abstract suspend fun setUsage(day: Long, packageName: String, foregroundMs: Long, openings: Int)

    @Query(
        "UPDATE daily_app_stats SET scrollHorizontalPx = scrollHorizontalPx + :horizontalPx, " +
            "scrollVerticalPx = scrollVerticalPx + :verticalPx, " +
            "scrollMeasuredEvents = scrollMeasuredEvents + :measured, " +
            "scrollUnmeasuredEvents = scrollUnmeasuredEvents + :unmeasured " +
            "WHERE day = :day AND packageName = :packageName",
    )
    abstract suspend fun addScroll(
        day: Long,
        packageName: String,
        horizontalPx: Long,
        verticalPx: Long,
        measured: Int,
        unmeasured: Int,
    )

    @Query("UPDATE day_coverage SET usageMeasured = 1 WHERE day = :day")
    abstract suspend fun markUsageMeasured(day: Long)

    @Query("UPDATE day_coverage SET scrollServiceMs = scrollServiceMs + :ms WHERE day = :day")
    abstract suspend fun addServiceTime(day: Long, ms: Long)

    @Query("DELETE FROM daily_app_stats WHERE day < :day")
    abstract suspend fun deleteAppsBefore(day: Long)

    @Query("DELETE FROM day_coverage WHERE day < :day")
    abstract suspend fun deleteCoverageBefore(day: Long)

    @Query("DELETE FROM daily_app_stats")
    abstract suspend fun deleteAllApps()

    @Query("DELETE FROM day_coverage")
    abstract suspend fun deleteAllCoverage()

    @Query("SELECT * FROM daily_app_stats WHERE day = :day ORDER BY foregroundMs DESC, scrollVerticalPx DESC")
    abstract fun observeApps(day: Long): Flow<List<DailyAppStatsEntity>>

    @Query(
        "SELECT day, SUM(foregroundMs) AS foregroundMs, SUM(openings) AS openings, " +
            "SUM(scrollHorizontalPx) AS scrollHorizontalPx, SUM(scrollVerticalPx) AS scrollVerticalPx, " +
            "SUM(scrollMeasuredEvents) AS scrollMeasuredEvents, SUM(scrollUnmeasuredEvents) AS scrollUnmeasuredEvents " +
            "FROM daily_app_stats WHERE day BETWEEN :from AND :to GROUP BY day ORDER BY day",
    )
    abstract fun observeDailyTotals(from: Long, to: Long): Flow<List<DailyTotalsRow>>

    @Query("SELECT * FROM day_coverage WHERE day BETWEEN :from AND :to ORDER BY day")
    abstract fun observeCoverage(from: Long, to: Long): Flow<List<DayCoverageEntity>>

    @Transaction
    open suspend fun replaceUsageForDay(day: Long, apps: List<AppUsage>, usageMeasured: Boolean) {
        insertCoverageIgnore(DayCoverageEntity(day))
        if (usageMeasured) markUsageMeasured(day)
        resetUsage(day)
        for (app in apps) {
            insertAppIgnore(DailyAppStatsEntity(day, app.packageName))
            setUsage(day, app.packageName, app.foregroundMs, app.openings)
        }
    }

    @Transaction
    open suspend fun applyScroll(day: Long, pending: List<PendingScroll>, serviceMs: Long) {
        insertCoverageIgnore(DayCoverageEntity(day))
        if (serviceMs > 0) addServiceTime(day, serviceMs)
        for (p in pending) {
            insertAppIgnore(DailyAppStatsEntity(p.day, p.packageName))
            addScroll(p.day, p.packageName, p.horizontalPx, p.verticalPx, p.measured, p.unmeasured)
        }
    }

    @Transaction
    open suspend fun deleteBefore(day: Long) {
        deleteAppsBefore(day)
        deleteCoverageBefore(day)
    }

    @Transaction
    open suspend fun clearAll() {
        deleteAllApps()
        deleteAllCoverage()
    }
}
