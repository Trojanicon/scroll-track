package com.scrolltrack.tracking.sync

import com.scrolltrack.data.local.StatsDao
import com.scrolltrack.data.preferences.UserSettingsRepository
import com.scrolltrack.tracking.TrackedAppPolicy
import com.scrolltrack.tracking.usage.UsageConfig
import com.scrolltrack.tracking.usage.UsageEventsResult
import com.scrolltrack.tracking.usage.UsageEventsSource
import com.scrolltrack.tracking.usage.UsageSessionCalculator
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

enum class SyncOutcome { Synced, PermissionMissing }

@Singleton
class UsageSyncer @Inject constructor(
    private val source: UsageEventsSource,
    private val policy: TrackedAppPolicy,
    private val dao: StatsDao,
    private val settings: UserSettingsRepository,
    private val clock: Clock,
) {
    private val mutex = Mutex()

    suspend fun sync(): SyncOutcome = mutex.withLock {
        syncLocked()
    }

    private suspend fun syncLocked(): SyncOutcome {
        val zone = clock.zone
        val nowMs = clock.millis()
        val today = LocalDate.now(clock).toEpochDay()
        val current = settings.current()
        val windows = UsageSyncPlanner.plan(today, nowMs, zone, current.lastUsageSyncDay, current.historyClearedAtMs)
        if (windows.isEmpty()) return SyncOutcome.Synced

        val events = when (val result = source.loadEvents(windows.first().startMs - LOOKBACK_MS, nowMs)) {
            UsageEventsResult.PermissionMissing -> return SyncOutcome.PermissionMissing
            is UsageEventsResult.Success -> result.events
        }
        val earliestEventDay = events.minOfOrNull {
            Instant.ofEpochMilli(it.timeMs).atZone(zone).toLocalDate().toEpochDay()
        }
        val calculator = UsageSessionCalculator(UsageConfig(), policy::isExcluded)
        for (window in windows) {
            val summary = calculator.calculate(events, window.startMs, window.endMs)
            val measured = earliestEventDay != null && window.day >= earliestEventDay
            dao.replaceUsageForDay(window.day, summary.apps, measured)
        }
        dao.deleteBefore(today - current.retentionDays)
        settings.setLastUsageSyncDay(today)
        return SyncOutcome.Synced
    }

    private companion object {
        const val LOOKBACK_MS = 6 * 60 * 60 * 1000L
    }
}
