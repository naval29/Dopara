package com.naval.dopara.util.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.dopara.util.common.Constants

/**
 * Creates notification channels required by the app.
 */
object NotificationChannels {

    /**
     * Creates all notification channels. Should be called once during app initialization.
     */
    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

            // Timer channel — low importance, persistent
            val timerChannel = NotificationChannel(
                Constants.CHANNEL_TIMER,
                "Timer",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Displays the remaining screen time"
                setShowBadge(false)
                enableVibration(false)
                setSound(null, null)
            }

            // Alerts channel — high importance, for important alerts
            val alertsChannel = NotificationChannel(
                Constants.CHANNEL_ALERTS,
                "Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Important alerts about screen time and face detection"
                enableVibration(true)
                enableLights(true)
            }

            // General channel — default importance
            val generalChannel = NotificationChannel(
                Constants.CHANNEL_GENERAL,
                "General",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "General notifications from Dopara"
            }

            notificationManager.createNotificationChannels(
                listOf(timerChannel, alertsChannel, generalChannel)
            )
        }
    }
}