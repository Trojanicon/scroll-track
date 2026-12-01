package com.scrolltrack.tracking.usage

import android.Manifest
import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Process
import com.scrolltrack.core.DispatcherProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AndroidUsageEventsSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dispatchers: DispatcherProvider,
) : UsageEventsSource {

    override suspend fun loadEvents(startMs: Long, endMs: Long): UsageEventsResult {
        if (!hasPermission()) return UsageEventsResult.PermissionMissing
        return withContext(dispatchers.io) {
            val manager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val events = manager.queryEvents(startMs, endMs)
            val records = ArrayList<UsageEventRecord>()
            val reusable = UsageEvents.Event()
            while (events.hasNextEvent()) {
                events.getNextEvent(reusable)
                val type = mapType(reusable.eventType) ?: continue
                records.add(
                    UsageEventRecord(
                        timeMs = reusable.timeStamp,
                        packageName = reusable.packageName.orEmpty(),
                        className = reusable.className.orEmpty(),
                        type = type,
                    ),
                )
            }
            UsageEventsResult.Success(records)
        }
    }

    private fun hasPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName,
        )
        return if (mode == AppOpsManager.MODE_DEFAULT) {
            context.checkCallingOrSelfPermission(Manifest.permission.PACKAGE_USAGE_STATS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            mode == AppOpsManager.MODE_ALLOWED
        }
    }

    private fun mapType(type: Int): UsageEventType? = when (type) {
        UsageEvents.Event.ACTIVITY_RESUMED -> UsageEventType.Resumed
        UsageEvents.Event.ACTIVITY_PAUSED -> UsageEventType.Paused
        UsageEvents.Event.ACTIVITY_STOPPED -> UsageEventType.Stopped
        UsageEvents.Event.SCREEN_NON_INTERACTIVE -> UsageEventType.ScreenOff
        UsageEvents.Event.KEYGUARD_SHOWN -> UsageEventType.KeyguardShown
        UsageEvents.Event.DEVICE_SHUTDOWN -> UsageEventType.Shutdown
        else -> null
    }
}
