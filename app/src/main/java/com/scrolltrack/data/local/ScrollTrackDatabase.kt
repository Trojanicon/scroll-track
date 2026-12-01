package com.scrolltrack.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration

@Database(
    entities = [DailyAppStatsEntity::class, DayCoverageEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class ScrollTrackDatabase : RoomDatabase() {
    abstract fun statsDao(): StatsDao

    companion object {
        const val NAME = "scrolltrack.db"
        val MIGRATIONS: Array<Migration> = emptyArray()
    }
}
