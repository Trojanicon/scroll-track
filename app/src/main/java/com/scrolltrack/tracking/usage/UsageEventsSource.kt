package com.scrolltrack.tracking.usage

sealed interface UsageEventsResult {
    data class Success(val events: List<UsageEventRecord>) : UsageEventsResult
    data object PermissionMissing : UsageEventsResult
}

interface UsageEventsSource {
    suspend fun loadEvents(startMs: Long, endMs: Long): UsageEventsResult
}
