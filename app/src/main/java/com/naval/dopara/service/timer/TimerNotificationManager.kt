package com.naval.dopara.service.timer

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.dopara.R
import com.dopara.util.common.Constants

/**
 * Manages the persistent timer notification.
 */
class TimerNotificationManager(private val context: Context) {

    private val notificationManager by lazy {
        context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
    }

    fun updateNotification(
        remainingTime: String,
        isPaused: Boolean,
        isExpired: Boolean
    ) {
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
            .setOngoing(!isExpired)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)

        if (!isExpired) {
            if (isPaused) {
                val resumeIntent = PendingIntent.getService(
                    context, 1,
                    Intent(context, TimerForegroundService::class.java).apply {
                        action = Constants.ACTION_RESUME_TIMER
                    },
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                builder.addAction(R.drawable.ic_play, "Resume", resumeIntent)
            } else {
                val pauseIntent = PendingIntent.getService(
                    context, 0,
                    Intent(context, TimerForegroundService::class.java).apply {
                        action = Constants.ACTION_PAUSE_TIMER
                    },
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                builder.addAction(R.drawable.ic_pause, "Pause", pauseIntent)
            }
        }

        notificationManager.notify(Constants.NOTIFICATION_ID_TIMER, builder.build())
    }
}