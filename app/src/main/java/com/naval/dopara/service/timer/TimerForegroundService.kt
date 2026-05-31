package com.naval.dopara.service.timer

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.dopara.data.repository.AppBlockingRepository
import com.dopara.data.repository.TimerRepository
import com.dopara.util.common.AppLogger
import com.dopara.util.common.Constants
import com.dopara.util.notification.NotificationHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Foreground service that runs the screen time timer.
 * Updates elapsed time every second, updates the persistent notification,
 * and triggers app blocking when the timer expires.
 */
@AndroidEntryPoint
class TimerForegroundService : Service() {

    @Inject lateinit var timerRepository: TimerRepository
    @Inject lateinit var appBlockingRepository: AppBlockingRepository
    @Inject lateinit var notificationHelper: NotificationHelper

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var timerJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            Constants.ACTION_START_TIMER -> startTimer()
            Constants.ACTION_PAUSE_TIMER -> pauseTimer()
            Constants.ACTION_RESUME_TIMER -> resumeTimer()
            Constants.ACTION_STOP_TIMER -> stopTimer()
            else -> startTimer()
        }
        return START_STICKY
    }

    private fun startTimer() {
        val notification = notificationHelper.createTimerNotification("Initializing...")
        startForeground(Constants.NOTIFICATION_ID_TIMER, notification)

        timerJob = scope.launch {
            var lastTickTime = System.currentTimeMillis()

            while (isActive) {
                delay(1000L) // Tick every second

                val currentTime = System.currentTimeMillis()
                val elapsed = currentTime - lastTickTime
                lastTickTime = currentTime

                // Update elapsed time in database
                timerRepository.updateElapsedTime(elapsed)

                // Get current timer state
                val timerState = timerRepository.getTimerState().first()

                // Update notification
                val notification = notificationHelper.createTimerNotification(
                    remainingTime = formatTime(timerState.remainingTimeMillis),
                    isPaused = timerState.isPaused,
                    isExpired = timerState.isExpired
                )
                val manager = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
                manager.notify(Constants.NOTIFICATION_ID_TIMER, notification)

                // Check if timer expired
                if (timerState.isExpired) {
                    handleTimerExpired()
                    break
                }
            }
        }
    }

    private suspend fun handleTimerExpired() {
        AppLogger.d("Timer expired - activating app blocking")
        appBlockingRepository.activateBlocking()

        // Broadcast timer expired
        sendBroadcast(Intent(Constants.ACTION_TIMER_EXPIRED).apply {
            setPackage(packageName)
        })

        // Show overtime notification
        notificationHelper.showOvertimeNotification()
    }

    private fun pauseTimer() {
        scope.launch {
            timerRepository.pauseTimer()
        }
    }

    private fun resumeTimer() {
        scope.launch {
            timerRepository.resumeTimer()
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        timerJob?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    private fun formatTime(millis: Long): String {
        val hours = java.util.concurrent.TimeUnit.MILLISECONDS.toHours(millis)
        val minutes = java.util.concurrent.TimeUnit.MILLISECONDS.toMinutes(millis) % 60
        val seconds = java.util.concurrent.TimeUnit.MILLISECONDS.toSeconds(millis) % 60

        return if (hours > 0) {
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format("%02d:%02d", minutes, seconds)
        }
    }
}