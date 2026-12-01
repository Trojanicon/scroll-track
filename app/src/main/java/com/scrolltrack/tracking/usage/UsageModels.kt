package com.scrolltrack.tracking.usage

enum class UsageEventType {
    Resumed,
    Paused,
    Stopped,
    ScreenOff,
    KeyguardShown,
    Shutdown,
}

data class UsageEventRecord(
    val timeMs: Long,
    val packageName: String,
    val className: String,
    val type: UsageEventType,
)

data class UsageConfig(val reopenGapMs: Long = 5_000L)

data class AppUsage(
    val packageName: String,
    val foregroundMs: Long,
    val openings: Int,
)

data class UsageSummary(
    val windowStartMs: Long,
    val windowEndMs: Long,
    val apps: List<AppUsage>,
) {
    val totalForegroundMs: Long get() = apps.sumOf { it.foregroundMs }
    val totalOpenings: Int get() = apps.sumOf { it.openings }
}

sealed interface UsageLoadResult {
    data object PermissionMissing : UsageLoadResult
    data class Ready(val summary: UsageSummary) : UsageLoadResult
}
