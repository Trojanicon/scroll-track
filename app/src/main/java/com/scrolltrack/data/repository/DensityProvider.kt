package com.scrolltrack.data.repository

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton

interface DensityProvider {
    val xdpi: Float
    val ydpi: Float
}

@Singleton
class AndroidDensityProvider @Inject constructor(
    @ApplicationContext private val context: Context,
) : DensityProvider {
    override val xdpi: Float get() = context.resources.displayMetrics.xdpi
    override val ydpi: Float get() = context.resources.displayMetrics.ydpi
}

@Module
@InstallIn(SingletonComponent::class)
abstract class DensityModule {
    @Binds
    abstract fun bindDensityProvider(impl: AndroidDensityProvider): DensityProvider
}
