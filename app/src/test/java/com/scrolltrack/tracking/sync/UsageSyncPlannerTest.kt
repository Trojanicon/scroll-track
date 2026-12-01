package com.scrolltrack.tracking.sync

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class UsageSyncPlannerTest {
    private val zone = ZoneId.of("UTC")
    private val today = LocalDate.of(2026, 11, 4).toEpochDay()
    private val todayStart = UsageSyncPlanner.dayStartMs(today, zone)
    private val now = todayStart + 3_600_000L

    @Test
    fun firstSyncLooksBackTheMaximumNumberOfDays() {
        val plan = UsageSyncPlanner.plan(today, now, zone, null, 0L)
        assertEquals(8, plan.size)
        assertEquals(today - 7, plan.first().day)
        assertEquals(today, plan.last().day)
        assertEquals(now, plan.last().endMs)
    }

    @Test
    fun laterSyncStartsFromTheLastSyncedDay() {
        val plan = UsageSyncPlanner.plan(today, now, zone, today - 1, 0L)
        assertEquals(listOf(today - 1, today), plan.map { it.day })
    }

    @Test
    fun veryOldLastSyncIsCappedToTheMaximum() {
        val plan = UsageSyncPlanner.plan(today, now, zone, today - 60, 0L)
        assertEquals(today - 7, plan.first().day)
    }

    @Test
    fun clearedHistoryDropsEarlierDaysAndClipsToday() {
        val clearedAt = now - 1_000L
        val plan = UsageSyncPlanner.plan(today, now, zone, today - 3, clearedAt)
        assertEquals(1, plan.size)
        assertEquals(clearedAt, plan.single().startMs)
        assertEquals(now, plan.single().endMs)
    }

    @Test
    fun windowsDoNotOverlapAndCoverWholeDays() {
        val plan = UsageSyncPlanner.plan(today, now, zone, today - 2, 0L)
        assertEquals(plan[0].endMs, plan[1].startMs)
        assertEquals(plan[1].endMs, plan[2].startMs)
    }

    @Test
    fun futureLastSyncDayGivesNoWindows() {
        val plan = UsageSyncPlanner.plan(today, now, zone, today + 3, 0L)
        assertTrue(plan.isEmpty())
    }
}
