package com.scrolltrack.data.di

import android.content.Context
import androidx.room.Room
import com.scrolltrack.data.local.ScrollTrackDatabase
import com.scrolltrack.data.local.StatsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ScrollTrackDatabase =
        Room.databaseBuilder(context, ScrollTrackDatabase::class.java, ScrollTrackDatabase.NAME)
            .addMigrations(*ScrollTrackDatabase.MIGRATIONS)
            .build()

    @Provides
    fun provideStatsDao(database: ScrollTrackDatabase): StatsDao = database.statsDao()
}
