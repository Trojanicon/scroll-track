package com.scrolltrack.tracking.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class UsageSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val syncer: UsageSyncer,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        syncer.sync()
        return Result.success()
    }
}
