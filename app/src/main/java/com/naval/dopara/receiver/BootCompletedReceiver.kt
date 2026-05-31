package com.naval.dopara.receiver

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.dopara.service.timer.TimerForegroundService
import com.dopara.util.common.AppLogger
import com.dopara.worker.MidnightResetWorker
import com.dopara.worker.PeriodicFaceScanWorker
import com.dopara.data.local.preferences.PreferencesManager

/**
 * Receiver that starts all necessary services and schedules workers
 * when the device finishes booting.
 */
class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        AppLogger.d("BootCompletedReceiver: Device booted, starting services")

        val preferencesManager = PreferencesManager(context)
        if (!preferencesManager.isSetupCompleted) {
            AppLogger.d("BootCompletedReceiver: Setup not completed, skipping")
            return
        }

        // Start timer foreground service
        val serviceIntent = Intent(context, TimerForegroundService::class.java).apply {
            action = "com.dopara.START_TIMER"
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }

        // Schedule workers
        PeriodicFaceScanWorker.schedule(context)
        MidnightResetWorker.scheduleNextReset(context)
    }
}