package com.naval.dopara.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.dopara.data.local.database.dao.FaceScanLogDao
import com.dopara.util.common.AppLogger
import com.dopara.util.common.Constants
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

/**
 * Worker that cleans up old face scan logs and database entries.
 * Runs daily to keep the database lean.
 */
@HiltWorker
class CleanupWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val faceScanLogDao: FaceScanLogDao
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        AppLogger.d("CleanupWorker: Starting cleanup")

        return try {
            val cutoffTime = System.currentTimeMillis() -
                    TimeUnit.DAYS.toMillis(Constants.CLEANUP_DAYS_OLD.toLong())

            faceScanLogDao.deleteOldLogs(cutoffTime)

            AppLogger.d("CleanupWorker: Cleanup completed")
            Result.success()
        } catch (e: Exception) {
            AppLogger.e("CleanupWorker failed", e)
            Result.success() // Non-critical, don't retry
        }
    }

    companion object {
        const val WORK_NAME = "cleanup"

        fun schedule(context: Context) {
            val workRequest = PeriodicWorkRequestBuilder<CleanupWorker>(
                1, TimeUnit.DAYS
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}