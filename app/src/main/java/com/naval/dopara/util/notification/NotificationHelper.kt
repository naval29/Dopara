package com.naval.dopara.util.notification

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.dopara.R
import com.dopara.util.common.Constants

/**
 * Builds all notifications for the Dopara app.
 */
class NotificationHelper(private val context: Context) {

    private val notificationManager by lazy {
        context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
    }

    /**
     * Creates the persistent timer notification with pause/resume action.
     */
    fun createTimerNotification(
        remainingTime: String,
        isPaused: Boolean = false,
        isExpired: Boolean = false
    ): android.app.Notification {

        val title = when {
            isExpired -> "Time's Up!"
            isPaused -> "Timer Paused"
            else -> "Dopara Active"
        }

        val text = when {
            isExpired -> "Daily limit reached"
            isPaused -> "Face not detected"
            else -> "Time remaining: $remainingTime"
        }

        val builder = NotificationCompat.Builder(context, Constants.CHANNEL_TIMER)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_timer)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)

        // Add pause/resume action based on current state
        // The action intents are handled by TimerForegroundService
        if (!isExpired) {
            if (isPaused) {
                val resumeIntent = PendingIntent.getService(
                    context, 1,
                    Intent(context, com.dopara.service.timer.TimerForegroundService::class.java).apply {
                        action = Constants.ACTION_RESUME_TIMER
                    },
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                builder.addAction(R.drawable.ic_play, "Resume", resumeIntent)
            } else {
                val pauseIntent = PendingIntent.getService(
                    context, 0,
                    Intent(context, com.dopara.service.timer.TimerForegroundService::class.java).apply {
                        action = Constants.ACTION_PAUSE_TIMER
                    },
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                builder.addAction(R.drawable.ic_pause, "Pause", pauseIntent)
            }
        }

        return builder.build()
    }

    /**
     * Shows a notification when face is not detected during periodic scan.
     */
    fun showFaceNotDetectedNotification() {
        val notification = NotificationCompat.Builder(context, Constants.CHANNEL_ALERTS)
            .setContentTitle("Face Not Detected")
            .setContentText("Timer paused. Look at your phone to resume.")
            .setSmallIcon(R.drawable.ic_face_scan)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(Constants.NOTIFICATION_ID_FACE_ALERT, notification)
    }

    /**
     * Shows a notification when the daily time limit has been exceeded.
     */
    fun showOvertimeNotification() {
        val notification = NotificationCompat.Builder(context, Constants.CHANNEL_ALERTS)
            .setContentTitle("Daily Limit Reached")
            .setContentText("Selected apps are now blocked until midnight")
            .setSmallIcon(R.drawable.ic_block)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(Constants.NOTIFICATION_ID_OVERTIME, notification)
    }

    /**
     * Shows a notification when the timer is reset at midnight.
     */
    fun showTimerResetNotification() {
        val notification = NotificationCompat.Builder(context, Constants.CHANNEL_GENERAL)
            .setContentTitle("Timer Reset")
            .setContentText("Daily screen time has been reset. Apps are unblocked.")
            .setSmallIcon(R.drawable.ic_timer)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(Constants.NOTIFICATION_ID_TIMER_RESET, notification)
    }

    /**
     * Removes a specific notification by ID.
     */
    fun cancelNotification(notificationId: Int) {
        notificationManager.cancel(notificationId)
    }

    /**
     * Removes all Dopara notifications.
     */
    fun cancelAllNotifications() {
        notificationManager.cancelAll()
    }
}