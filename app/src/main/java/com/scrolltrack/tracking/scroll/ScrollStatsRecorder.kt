package com.scrolltrack.tracking.scroll

import com.scrolltrack.core.DispatcherProvider
import com.scrolltrack.data.local.StatsDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScrollStatsRecorder @Inject constructor(
    private val dao: StatsDao,
    private val clock: Clock,
    private val dispatchers: DispatcherProvider,
) {
    private class Snapshot(val day: Long, val pending: List<PendingScroll>, val serviceMs: Long)

    private val lock = Any()
    private val accumulator = ScrollAccumulator()
    private var lastTickMs: Long? = null
    private val scope = CoroutineScope(SupervisorJob() + dispatchers.io)

    fun record(packageName: String, measurement: ScrollMeasurement) {
        val day = LocalDate.now(clock).toEpochDay()
        synchronized(lock) { accumulator.add(day, packageName, measurement) }
    }

    fun onServiceConnected() {
        synchronized(lock) { lastTickMs = clock.millis() }
    }

    fun onServiceDisconnected() {
        val snapshot = takeSnapshot(stop = true)
        scope.launch { persist(snapshot) }
    }

    suspend fun flush() {
        persist(takeSnapshot(stop = false))
    }

    fun discardPending() {
        synchronized(lock) { accumulator.drain() }
    }

    private fun takeSnapshot(stop: Boolean): Snapshot = synchronized(lock) {
        val now = clock.millis()
        val elapsed = lastTickMs?.let { now - it } ?: 0L
        lastTickMs = if (stop || lastTickMs == null) null else now
        Snapshot(LocalDate.now(clock).toEpochDay(), accumulator.drain(), elapsed.coerceAtLeast(0L))
    }

    private suspend fun persist(snapshot: Snapshot) {
        if (snapshot.pending.isEmpty() && snapshot.serviceMs <= 0L) return
        withContext(dispatchers.io) { dao.applyScroll(snapshot.day, snapshot.pending, snapshot.serviceMs) }
    }
}
