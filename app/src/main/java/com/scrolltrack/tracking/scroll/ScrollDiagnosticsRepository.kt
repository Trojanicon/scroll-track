package com.scrolltrack.tracking.scroll

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScrollDiagnosticsRepository @Inject constructor() {
    private val aggregator = ScrollDiagnosticsAggregator()
    private var dirty = false

    private val _snapshot = MutableStateFlow(aggregator.snapshot())
    val snapshot: StateFlow<ScrollDiagnosticsSnapshot> = _snapshot.asStateFlow()

    private val _serviceConnected = MutableStateFlow(false)
    val serviceConnected: StateFlow<Boolean> = _serviceConnected.asStateFlow()

    private val _includeNotImportantViews = MutableStateFlow(false)
    val includeNotImportantViews: StateFlow<Boolean> = _includeNotImportantViews.asStateFlow()

    fun record(packageName: String, measurement: ScrollMeasurement, xdpi: Float, ydpi: Float) {
        aggregator.record(packageName, measurement, xdpi, ydpi)
        dirty = true
    }

    fun publishIfDirty() {
        if (!dirty) return
        dirty = false
        _snapshot.value = aggregator.snapshot()
    }

    fun reset() {
        aggregator.reset()
        dirty = false
        _snapshot.value = aggregator.snapshot()
    }

    fun setServiceConnected(connected: Boolean) {
        _serviceConnected.value = connected
    }

    fun setIncludeNotImportantViews(enabled: Boolean) {
        _includeNotImportantViews.value = enabled
    }
}
