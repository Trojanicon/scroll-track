package com.scrolltrack.tracking.usage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UsageSessionCalculatorTest {
    private val calculator = UsageSessionCalculator()

    private fun ev(timeMs: Long, pkg: String, type: UsageEventType, cls: String = "Main") =
        UsageEventRecord(timeMs, pkg, cls, type)

    private fun usageOf(summary: UsageSummary, pkg: String) = summary.apps.first { it.packageName == pkg }

    @Test
    fun singleSessionCountsTimeAndOneOpening() {
        val summary = calculator.calculate(
            listOf(ev(1_000, "a", UsageEventType.Resumed), ev(61_000, "a", UsageEventType.Paused)),
            0, 100_000,
        )
        assertEquals(60_000L, usageOf(summary, "a").foregroundMs)
        assertEquals(1, usageOf(summary, "a").openings)
    }

    @Test
    fun switchingBetweenAppsSplitsTime() {
        val summary = calculator.calculate(
            listOf(
                ev(0, "a", UsageEventType.Resumed),
                ev(10_000, "a", UsageEventType.Paused),
                ev(10_000, "b", UsageEventType.Resumed),
                ev(25_000, "b", UsageEventType.Paused),
            ),
            0, 100_000,
        )
        assertEquals(10_000L, usageOf(summary, "a").foregroundMs)
        assertEquals(15_000L, usageOf(summary, "b").foregroundMs)
        assertEquals(2, summary.totalOpenings)
    }

    @Test
    fun movingBetweenScreensOfOneAppIsOneOpening() {
        val summary = calculator.calculate(
            listOf(
                ev(0, "a", UsageEventType.Resumed, "One"),
                ev(4_000, "a", UsageEventType.Resumed, "Two"),
                ev(4_000, "a", UsageEventType.Paused, "One"),
                ev(10_000, "a", UsageEventType.Paused, "Two"),
            ),
            0, 100_000,
        )
        assertEquals(10_000L, usageOf(summary, "a").foregroundMs)
        assertEquals(1, usageOf(summary, "a").openings)
    }

    @Test
    fun quickReturnWithinGapIsTheSameOpening() {
        val summary = calculator.calculate(
            listOf(
                ev(0, "a", UsageEventType.Resumed),
                ev(5_000, "a", UsageEventType.Paused),
                ev(7_000, "a", UsageEventType.Resumed),
                ev(12_000, "a", UsageEventType.Paused),
            ),
            0, 100_000,
        )
        assertEquals(10_000L, usageOf(summary, "a").foregroundMs)
        assertEquals(1, usageOf(summary, "a").openings)
    }

    @Test
    fun returnAfterTheGapIsANewOpening() {
        val summary = calculator.calculate(
            listOf(
                ev(0, "a", UsageEventType.Resumed),
                ev(5_000, "a", UsageEventType.Paused),
                ev(11_000, "a", UsageEventType.Resumed),
                ev(14_000, "a", UsageEventType.Paused),
            ),
            0, 100_000,
        )
        assertEquals(8_000L, usageOf(summary, "a").foregroundMs)
        assertEquals(2, usageOf(summary, "a").openings)
    }

    @Test
    fun anotherAppTakingOverEndsThePreviousSession() {
        val summary = calculator.calculate(
            listOf(
                ev(0, "a", UsageEventType.Resumed),
                ev(4_000, "b", UsageEventType.Resumed),
                ev(9_000, "b", UsageEventType.Paused),
            ),
            0, 100_000,
        )
        assertEquals(4_000L, usageOf(summary, "a").foregroundMs)
        assertEquals(5_000L, usageOf(summary, "b").foregroundMs)
    }

    @Test
    fun screenOffEndsTheSessionAndBlocksMerging() {
        val summary = calculator.calculate(
            listOf(
                ev(0, "a", UsageEventType.Resumed),
                ev(3_000, "a", UsageEventType.ScreenOff, ""),
                ev(3_500, "a", UsageEventType.Resumed),
                ev(6_500, "a", UsageEventType.Paused),
            ),
            0, 100_000,
        )
        assertEquals(6_000L, usageOf(summary, "a").foregroundMs)
        assertEquals(2, usageOf(summary, "a").openings)
    }

    @Test
    fun openSessionIsClosedAtTheWindowEnd() {
        val summary = calculator.calculate(listOf(ev(1_000, "a", UsageEventType.Resumed)), 0, 61_000)
        assertEquals(60_000L, usageOf(summary, "a").foregroundMs)
    }

    @Test
    fun sessionStartedBeforeTheWindowIsClippedAndNotCountedAsAnOpening() {
        val summary = calculator.calculate(
            listOf(ev(5_000, "a", UsageEventType.Resumed), ev(20_000, "a", UsageEventType.Paused)),
            10_000, 70_000,
        )
        assertEquals(10_000L, usageOf(summary, "a").foregroundMs)
        assertEquals(0, usageOf(summary, "a").openings)
    }

    @Test
    fun excludedPackagesAreHiddenButStillEndOtherSessions() {
        val withExclusion = UsageSessionCalculator(isExcluded = { it == "launcher" })
        val summary = withExclusion.calculate(
            listOf(
                ev(0, "a", UsageEventType.Resumed),
                ev(4_000, "launcher", UsageEventType.Resumed),
                ev(6_000, "a", UsageEventType.Resumed),
                ev(10_000, "a", UsageEventType.Paused),
            ),
            0, 100_000,
        )
        assertTrue(summary.apps.none { it.packageName == "launcher" })
        assertEquals(8_000L, usageOf(summary, "a").foregroundMs)
        assertEquals(2, usageOf(summary, "a").openings)
    }

    @Test
    fun pauseForANonCurrentScreenIsIgnored() {
        val summary = calculator.calculate(
            listOf(
                ev(0, "a", UsageEventType.Resumed, "One"),
                ev(2_000, "a", UsageEventType.Resumed, "Two"),
                ev(3_000, "a", UsageEventType.Paused, "One"),
                ev(9_000, "a", UsageEventType.Paused, "Two"),
            ),
            0, 100_000,
        )
        assertEquals(9_000L, usageOf(summary, "a").foregroundMs)
    }

    @Test
    fun deviceShutdownEndsTheSession() {
        val summary = calculator.calculate(
            listOf(ev(0, "a", UsageEventType.Resumed), ev(5_000, "a", UsageEventType.Shutdown, "")),
            0, 100_000,
        )
        assertEquals(5_000L, usageOf(summary, "a").foregroundMs)
    }

    @Test
    fun appsAreSortedByTimeAndTotalsAreSummed() {
        val summary = calculator.calculate(
            listOf(
                ev(0, "short", UsageEventType.Resumed),
                ev(2_000, "short", UsageEventType.Paused),
                ev(2_000, "long", UsageEventType.Resumed),
                ev(12_000, "long", UsageEventType.Paused),
            ),
            0, 100_000,
        )
        assertEquals(listOf("long", "short"), summary.apps.map { it.packageName })
        assertEquals(12_000L, summary.totalForegroundMs)
        assertEquals(2, summary.totalOpenings)
    }

    @Test
    fun noEventsGivesAnEmptySummary() {
        val summary = calculator.calculate(emptyList(), 0, 100_000)
        assertTrue(summary.apps.isEmpty())
        assertEquals(0L, summary.totalForegroundMs)
    }

    @Test
    fun unsortedEventsAreOrderedByTime() {
        val summary = calculator.calculate(
            listOf(ev(9_000, "a", UsageEventType.Paused), ev(1_000, "a", UsageEventType.Resumed)),
            0, 100_000,
        )
        assertEquals(8_000L, usageOf(summary, "a").foregroundMs)
    }
}
