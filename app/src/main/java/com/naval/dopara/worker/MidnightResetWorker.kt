package com.naval.dopara.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.dopara.data.repository.AppBlockingRepository
import com.dopara.data.repository.TimerRepository
import com.dopara.util.common.AppLogger
import com.dopara.util.common.DateTimeUtil
import com.dopara.util.notification.NotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Worker that resets the timer and deactivates blocking at midnight.
 */
@HiltWorker
class MidnightResetWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val timerRepository: TimerRepository,
    private val appBlockingRepository: AppBlockingRepository,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        AppLogger.d("MidnightResetWorker: Resetting timer")

        return try {
            // Reset timer
            timerRepository.resetTimer()

            // Deactivate app blocking
            appBlockingRepository.deactivateBlocking()

            // Show notification
            notificationHelper.showTimerResetNotification()

            // Schedule next midnight reset
            scheduleNextReset(applicationContext)

            Result.success()
        } catch (e: Exception) {
            AppLogger.e("MidnightResetWorker failed", e)
            Result.retry()
        }
    }

    companion object {
        const val WORK_NAME = "midnight_reset"

        fun scheduleNextReset(context: Context) {
            val now = Calendar.getInstance()
            val midnight = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.DAY_OF_YEAR, 1)
            }

            val delay = midnight.timeInMillis - now.timeInMillis

            val workRequest = OneTimeWorkRequestBuilder<MidnightResetWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                workRequest
            )

            AppLogger.d("Midnight reset scheduled in ${delay / 1000 / 60} minutes")
        }
    }
}