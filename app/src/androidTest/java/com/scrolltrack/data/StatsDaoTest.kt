package com.scrolltrack.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.scrolltrack.data.local.ScrollTrackDatabase
import com.scrolltrack.data.local.StatsDao
import com.scrolltrack.tracking.scroll.PendingScroll
import com.scrolltrack.tracking.usage.AppUsage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StatsDaoTest {
    private lateinit var db: ScrollTrackDatabase
    private lateinit var dao: StatsDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            ScrollTrackDatabase::class.java,
        ).allowMainThreadQueries().build()
        dao = db.statsDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun scrollIsAccumulatedAcrossFlushes() = runBlocking {
        val pending = listOf(PendingScroll(10, "a", 100, 200, 2, 1))
        dao.applyScroll(10, pending, 1_000)
        dao.applyScroll(10, pending, 1_000)
        val app = dao.observeApps(10).first().single()
        assertEquals(200L, app.scrollHorizontalPx)
        assertEquals(400L, app.scrollVerticalPx)
        assertEquals(4, app.scrollMeasuredEvents)
        assertEquals(2, app.scrollUnmeasuredEvents)
        assertEquals(2_000L, dao.observeCoverage(10, 10).first().single().scrollServiceMs)
    }

    @Test
    fun usageReplacementResetsOldValues() = runBlocking {
        dao.replaceUsageForDay(10, listOf(AppUsage("a", 5_000, 2), AppUsage("b", 1_000, 1)), true)
        dao.replaceUsageForDay(10, listOf(AppUsage("a", 7_000, 3)), true)
        val apps = dao.observeApps(10).first().associateBy { it.packageName }
        assertEquals(7_000L, apps.getValue("a").foregroundMs)
        assertEquals(3, apps.getValue("a").openings)
        assertEquals(0L, apps.getValue("b").foregroundMs)
        assertTrue(dao.observeCoverage(10, 10).first().single().usageMeasured)
    }

    @Test
    fun usageSyncKeepsScrollData() = runBlocking {
        dao.applyScroll(10, listOf(PendingScroll(10, "a", 0, 500, 1, 0)), 0)
        dao.replaceUsageForDay(10, listOf(AppUsage("a", 5_000, 2)), true)
        val app = dao.observeApps(10).first().single()
        assertEquals(500L, app.scrollVerticalPx)
        assertEquals(5_000L, app.foregroundMs)
    }

    @Test
    fun dailyTotalsAreSummedPerDay() = runBlocking {
        dao.replaceUsageForDay(10, listOf(AppUsage("a", 5_000, 2), AppUsage("b", 1_000, 1)), true)
        dao.replaceUsageForDay(11, listOf(AppUsage("a", 2_000, 1)), true)
        val totals = dao.observeDailyTotals(10, 11).first()
        assertEquals(listOf(10L, 11L), totals.map { it.day })
        assertEquals(6_000L, totals[0].foregroundMs)
        assertEquals(3, totals[0].openings)
    }

    @Test
    fun deleteBeforeRemovesOldDaysOnly() = runBlocking {
        dao.replaceUsageForDay(5, listOf(AppUsage("a", 1_000, 1)), true)
        dao.replaceUsageForDay(10, listOf(AppUsage("a", 1_000, 1)), true)
        dao.deleteBefore(8)
        assertTrue(dao.observeApps(5).first().isEmpty())
        assertEquals(1, dao.observeApps(10).first().size)
        assertTrue(dao.observeCoverage(0, 20).first().all { it.day >= 8 })
    }

    @Test
    fun clearAllEmptiesBothTables() = runBlocking {
        dao.replaceUsageForDay(10, listOf(AppUsage("a", 1_000, 1)), true)
        dao.clearAll()
        assertTrue(dao.observeApps(10).first().isEmpty())
        assertTrue(dao.observeCoverage(0, 20).first().isEmpty())
    }
}
