package com.scrolltrack.tracking.scroll

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.scrolltrack.core.DispatcherProvider
import com.scrolltrack.tracking.TrackedAppPolicy
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ScrollTrackAccessibilityService : AccessibilityService() {

    @Inject
    lateinit var repository: ScrollDiagnosticsRepository

    @Inject
    lateinit var dispatchers: DispatcherProvider

    @Inject
    lateinit var policy: TrackedAppPolicy

    @Inject
    lateinit var recorder: ScrollStatsRecorder

    private var scope: CoroutineScope? = null
    private var processor: ScrollEventProcessor? = null
    private var xdpi = 0f
    private var ydpi = 0f

    override fun onServiceConnected() {
        super.onServiceConnected()
        val metrics = resources.displayMetrics
        xdpi = metrics.xdpi
        ydpi = metrics.ydpi
        processor = ScrollEventProcessor(
            maxPlausiblePx = maxOf(metrics.widthPixels, metrics.heightPixels) * JUMP_SCREEN_MULTIPLE,
        )
        val newScope = CoroutineScope(SupervisorJob() + dispatchers.main)
        scope = newScope
        newScope.launch {
            while (isActive) {
                delay(PUBLISH_INTERVAL_MS)
                repository.publishIfDirty()
            }
        }
        newScope.launch {
            repository.includeNotImportantViews.collect { applyNotImportantViewsFlag(it) }
        }
        newScope.launch {
            while (isActive) {
                delay(FLUSH_INTERVAL_MS)
                recorder.flush()
            }
        }
        recorder.onServiceConnected()
        repository.setServiceConnected(true)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED) return
        val sourcePackage = event.packageName?.toString() ?: return
        if (policy.isExcluded(sourcePackage)) return
        val raw = RawScrollEvent(
            packageName = sourcePackage,
            className = event.className?.toString().orEmpty(),
            eventTimeMs = event.eventTime,
            scrollX = event.scrollX,
            scrollY = event.scrollY,
            deltaX = event.scrollDeltaX,
            deltaY = event.scrollDeltaY,
        )
        val measurement = processor?.process(raw) ?: return
        repository.record(sourcePackage, measurement, xdpi, ydpi)
        recorder.record(sourcePackage, measurement)
    }

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        shutdown()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        shutdown()
        super.onDestroy()
    }

    private fun applyNotImportantViewsFlag(enabled: Boolean) {
        val info = serviceInfo ?: return
        val flag = AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS
        info.flags = if (enabled) info.flags or flag else info.flags and flag.inv()
        serviceInfo = info
    }

    private fun shutdown() {
        recorder.onServiceDisconnected()
        scope?.cancel()
        scope = null
        processor = null
        repository.setServiceConnected(false)
    }

    private companion object {
        const val PUBLISH_INTERVAL_MS = 500L
        const val FLUSH_INTERVAL_MS = 30_000L
        const val JUMP_SCREEN_MULTIPLE = 3
    }
}
