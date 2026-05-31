package com.naval.dopara.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.dopara.data.model.FaceScanResult
import com.dopara.data.model.TimerState
import com.dopara.data.repository.TimerRepository
import com.dopara.data.repository.UsageStatsRepository
import com.dopara.service.camera.FaceScanService
import com.dopara.util.common.AppLogger
import com.dopara.util.notification.NotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

/**
 * Worker that performs a periodic face scan every 30 seconds.
 * Pauses the timer if face is not verified, and continues if verified.
 */
@HiltWorker
class PeriodicFaceScanWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val timerRepository: TimerRepository,
    private val faceScanService: FaceScanService,
    private val usageStatsRepository: UsageStatsRepository,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        AppLogger.d("PeriodicFaceScanWorker: Starting face scan")

        return try {
            // Check if timer is active — fallback to NotConfigured if Flow is empty
            val timerState = try {
                timerRepository.getTimerState().first()
            } catch (_: NoSuchElementException) {
                TimerState.NotConfigured
            }
            if (timerState.isPaused || timerState.isExpired) {
                AppLogger.d("PeriodicFaceScanWorker: Timer not active, skipping scan")
                return Result.success()
            }

            // Perform face scan
            val scanResult = faceScanService.scanFaceInBackground()

            when (scanResult) {
                is FaceScanResult.Verified -> {
                    AppLogger.d("PeriodicFaceScanWorker: Face verified, continuing timer")
                    usageStatsRepository.logFaceScan(
                        isVerified = true,
                        confidenceScore = scanResult.confidenceScore,
                        scanType = "PERIODIC"
                    )
                }

                is FaceScanResult.NotVerified -> {
                    AppLogger.w("PeriodicFaceScanWorker: Face not verified, pausing timer")
                    timerRepository.pauseTimer()
                    usageStatsRepository.logFaceScan(
                        isVerified = false,
                        confidenceScore = scanResult.confidenceScore,
                        scanType = "PERIODIC"
                    )
                    notificationHelper.showFaceNotDetectedNotification()
                }

                is FaceScanResult.FaceNotDetected -> {
                    AppLogger.w("PeriodicFaceScanWorker: No face detected, pausing timer")
                    timerRepository.pauseTimer()
                    notificationHelper.showFaceNotDetectedNotification()
                }

                is FaceScanResult.NoDataStored -> {
                    AppLogger.w("PeriodicFaceScanWorker: No face data stored")
                }
            }

            Result.success()
        } catch (e: Exception) {
            AppLogger.e("PeriodicFaceScanWorker failed", e)
            Result.retry()
        }
    }

    companion object {
        const val WORK_NAME = "periodic_face_scan"

        fun schedule(context: Context) {
            val workRequest = PeriodicWorkRequestBuilder<PeriodicFaceScanWorker>(
                30, TimeUnit.SECONDS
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