package com.scrolltrack.tracking.usage

import com.scrolltrack.tracking.TrackedAppPolicy
import java.time.Clock
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsageStatsRepository @Inject constructor(
    private val source: UsageEventsSource,
    private val policy: TrackedAppPolicy,
    private val clock: Clock,
) {
    suspend fun loadToday(): UsageLoadResult {
        val nowMs = clock.millis()
        val zone = clock.zone
        val startMs = Instant.ofEpochMilli(nowMs)
            .atZone(zone)
            .toLocalDate()
            .atStartOfDay(zone)
            .toInstant()
            .toEpochMilli()
        return when (val result = source.loadEvents(startMs - LOOKBACK_MS, nowMs)) {
            UsageEventsResult.PermissionMissing -> UsageLoadResult.PermissionMissing
            is UsageEventsResult.Success -> UsageLoadResult.Ready(
                UsageSessionCalculator(UsageConfig(), policy::isExcluded)
                    .calculate(result.events, startMs, nowMs),
            )
        }
    }

    private companion object {
        const val LOOKBACK_MS = 6 * 60 * 60 * 1000L
    }
}
