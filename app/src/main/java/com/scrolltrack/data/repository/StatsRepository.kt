package com.scrolltrack.data.repository

import com.scrolltrack.data.local.StatsDao
import com.scrolltrack.data.preferences.UserSettingsRepository
import com.scrolltrack.domain.model.AppDayStats
import com.scrolltrack.domain.model.DayStats
import com.scrolltrack.tracking.scroll.ScrollStatsRecorder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StatsRepository @Inject constructor(
    private val dao: StatsDao,
    private val settings: UserSettingsRepository,
    private val density: DensityProvider,
    private val recorder: ScrollStatsRecorder,
    private val clock: Clock,
) {
    fun observeRange(from: Long, to: Long): Flow<List<DayStats>> =
        combine(dao.observeDailyTotals(from, to), dao.observeCoverage(from, to), settings.settings) { totals, coverage, s ->
            DayStatsMapper(density.xdpi, density.ydpi, s.calibrationFactor).range(from, to, totals, coverage)
        }

    fun observeApps(day: Long): Flow<List<AppDayStats>> =
        combine(dao.observeApps(day), settings.settings) { apps, s ->
            val mapper = DayStatsMapper(density.xdpi, density.ydpi, s.calibrationFactor)
            apps.map { mapper.app(it) }
        }

    suspend fun clearHistory() {
        recorder.discardPending()
        dao.clearAll()
        settings.recordHistoryCleared(clock.millis(), LocalDate.now(clock).toEpochDay())
    }
}
