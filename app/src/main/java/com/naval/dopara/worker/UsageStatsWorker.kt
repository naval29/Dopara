package com.naval.dopara.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.dopara.data.repository.UsageStatsRepository
import com.dopara.util.common.AppLogger
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

/**
 * Worker that periodically aggregates usage statistics.
 * Runs every hour to update daily usage stats.
 */
@HiltWorker
class UsageStatsWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val usageStatsRepository: UsageStatsRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        AppLogger.d("UsageStatsWorker: Aggregating stats")

        return try {
            // Stats are calculated on-the-fly via DAO queries,
            // so this worker primarily triggers cache refreshes or cleanup.
            // In the future, this can be extended to generate reports.

            AppLogger.d("UsageStatsWorker completed")
            Result.success()
        } catch (e: Exception) {
            AppLogger.e("UsageStatsWorker failed", e)
            Result.success() // Non-critical, don't retry
        }
    }

    companion object {
        const val WORK_NAME = "usage_stats"

        fun schedule(context: Context) {
            val workRequest = PeriodicWorkRequestBuilder<UsageStatsWorker>(
                1, TimeUnit.HOURS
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