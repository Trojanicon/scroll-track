package com.scrolltrack.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.userSettingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

data class UserSettings(
    val calibrationFactor: Double = DEFAULT_CALIBRATION,
    val retentionDays: Int = DEFAULT_RETENTION_DAYS,
    val lastUsageSyncDay: Long? = null,
    val historyClearedAtMs: Long = 0L,
) {
    companion object {
        const val DEFAULT_CALIBRATION = 1.0
        const val MIN_CALIBRATION = 0.5
        const val MAX_CALIBRATION = 2.0
        const val DEFAULT_RETENTION_DAYS = 365
        const val MIN_RETENTION_DAYS = 7
    }
}

@Singleton
class UserSettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val calibration = doublePreferencesKey("calibration_factor")
        val retention = intPreferencesKey("retention_days")
        val lastSyncDay = longPreferencesKey("last_usage_sync_day")
        val clearedAt = longPreferencesKey("history_cleared_at_ms")
    }

    val settings: Flow<UserSettings> = context.userSettingsDataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs ->
            UserSettings(
                calibrationFactor = prefs[Keys.calibration] ?: UserSettings.DEFAULT_CALIBRATION,
                retentionDays = prefs[Keys.retention] ?: UserSettings.DEFAULT_RETENTION_DAYS,
                lastUsageSyncDay = prefs[Keys.lastSyncDay],
                historyClearedAtMs = prefs[Keys.clearedAt] ?: 0L,
            )
        }

    suspend fun current(): UserSettings = settings.first()

    suspend fun setCalibrationFactor(value: Double) {
        val clamped = value.coerceIn(UserSettings.MIN_CALIBRATION, UserSettings.MAX_CALIBRATION)
        context.userSettingsDataStore.edit { it[Keys.calibration] = clamped }
    }

    suspend fun setRetentionDays(days: Int) {
        context.userSettingsDataStore.edit { it[Keys.retention] = days.coerceAtLeast(UserSettings.MIN_RETENTION_DAYS) }
    }

    suspend fun setLastUsageSyncDay(day: Long) {
        context.userSettingsDataStore.edit { it[Keys.lastSyncDay] = day }
    }

    suspend fun recordHistoryCleared(atMs: Long, today: Long) {
        context.userSettingsDataStore.edit {
            it[Keys.clearedAt] = atMs
            it[Keys.lastSyncDay] = today
        }
    }

    suspend fun clearSyncState() {
        context.userSettingsDataStore.edit { it.remove(Keys.lastSyncDay) }
    }
}
