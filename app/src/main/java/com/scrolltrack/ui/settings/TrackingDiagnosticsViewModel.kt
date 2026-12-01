package com.scrolltrack.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scrolltrack.data.repository.StatsRepository
import com.scrolltrack.domain.model.DayStats
import com.scrolltrack.tracking.scroll.ScrollDiagnosticsRepository
import com.scrolltrack.tracking.sync.UsageSyncer
import com.scrolltrack.tracking.usage.UsageLoadResult
import com.scrolltrack.tracking.usage.UsageStatsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class TrackingDiagnosticsViewModel @Inject constructor(
    private val repository: ScrollDiagnosticsRepository,
    private val usageRepository: UsageStatsRepository,
    private val statsRepository: StatsRepository,
    private val usageSyncer: UsageSyncer,
    clock: Clock,
) : ViewModel() {
    val snapshot = repository.snapshot
    val serviceConnected = repository.serviceConnected
    val includeNotImportantViews = repository.includeNotImportantViews

    private val _usage = MutableStateFlow<UsageLoadResult?>(null)
    val usage: StateFlow<UsageLoadResult?> = _usage.asStateFlow()

    private val today = LocalDate.now(clock).toEpochDay()

    val history: StateFlow<List<DayStats>> = statsRepository
        .observeRange(today - HISTORY_DAYS + 1, today)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setIncludeNotImportantViews(enabled: Boolean) = repository.setIncludeNotImportantViews(enabled)

    fun reset() = repository.reset()

    fun refreshUsage() {
        viewModelScope.launch { _usage.value = usageRepository.loadToday() }
    }

    fun syncNow() {
        viewModelScope.launch { usageSyncer.sync() }
    }

    fun clearHistory() {
        viewModelScope.launch {
            statsRepository.clearHistory()
            repository.reset()
        }
    }

    private companion object {
        const val HISTORY_DAYS = 7L
    }
}
