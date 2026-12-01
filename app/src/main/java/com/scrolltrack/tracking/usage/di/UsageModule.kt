package com.scrolltrack.tracking.usage.di

import com.scrolltrack.tracking.usage.AndroidUsageEventsSource
import com.scrolltrack.tracking.usage.UsageEventsSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class UsageModule {
    @Binds
    @Singleton
    abstract fun bindUsageEventsSource(impl: AndroidUsageEventsSource): UsageEventsSource
}
