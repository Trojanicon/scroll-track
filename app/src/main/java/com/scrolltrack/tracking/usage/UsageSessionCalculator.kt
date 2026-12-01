package com.scrolltrack.tracking.usage

class UsageSessionCalculator(
    private val config: UsageConfig = UsageConfig(),
    private val isExcluded: (String) -> Boolean = { false },
) {
    private data class Segment(
        val packageName: String,
        val startMs: Long,
        val endMs: Long,
        val startsOpening: Boolean,
    )

    private data class OpenSession(
        val packageName: String,
        val className: String,
        val startMs: Long,
        val startsOpening: Boolean,
    )

    private data class ClosedSession(val packageName: String, val endMs: Long)

    private class Totals {
        var foregroundMs = 0L
        var openings = 0
    }

    fun calculate(
        events: List<UsageEventRecord>,
        windowStartMs: Long,
        windowEndMs: Long,
    ): UsageSummary {
        val segments = ArrayList<Segment>()
        var current: OpenSession? = null
        var lastClosed: ClosedSession? = null

        fun close(atMs: Long) {
            val open = current ?: return
            if (atMs > open.startMs) {
                segments.add(Segment(open.packageName, open.startMs, atMs, open.startsOpening))
            }
            lastClosed = ClosedSession(open.packageName, atMs)
            current = null
        }

        for (event in events.sortedBy { it.timeMs }) {
            when (event.type) {
                UsageEventType.Resumed -> {
                    val open = current
                    if (open != null && open.packageName == event.packageName) {
                        current = open.copy(className = event.className)
                    } else {
                        if (open != null) close(event.timeMs)
                        val previous = lastClosed
                        val continues = previous != null &&
                            previous.packageName == event.packageName &&
                            event.timeMs - previous.endMs <= config.reopenGapMs
                        current = OpenSession(event.packageName, event.className, event.timeMs, !continues)
                    }
                }
                UsageEventType.Paused, UsageEventType.Stopped -> {
                    val open = current
                    if (open != null && open.packageName == event.packageName && open.className == event.className) {
                        close(event.timeMs)
                    }
                }
                UsageEventType.ScreenOff, UsageEventType.KeyguardShown, UsageEventType.Shutdown -> {
                    close(event.timeMs)
                    lastClosed = null
                }
            }
        }
        close(windowEndMs)

        val totals = LinkedHashMap<String, Totals>()
        for (segment in segments) {
            if (isExcluded(segment.packageName)) continue
            val from = maxOf(segment.startMs, windowStartMs)
            val to = minOf(segment.endMs, windowEndMs)
            val duration = if (to > from) to - from else 0L
            val opens = segment.startsOpening && segment.startMs >= windowStartMs && segment.startMs < windowEndMs
            if (duration == 0L && !opens) continue
            val entry = totals.getOrPut(segment.packageName) { Totals() }
            entry.foregroundMs += duration
            if (opens) entry.openings++
        }

        val apps = totals
            .map { (name, t) -> AppUsage(name, t.foregroundMs, t.openings) }
            .sortedWith(compareByDescending<AppUsage> { it.foregroundMs }.thenByDescending { it.openings })
        return UsageSummary(windowStartMs, windowEndMs, apps)
    }
}
