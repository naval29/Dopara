package com.naval.dopara.receiver

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.dopara.worker.MidnightResetWorker
import com.dopara.util.common.AppLogger
import java.util.Calendar

/**
 * Receiver triggered by AlarmManager at midnight to reset the timer.
 * Enqueues the MidnightResetWorker as a one-time work request.
 */
class MidnightResetReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        AppLogger.d("MidnightResetReceiver: Triggered")

        // Enqueue the midnight reset worker
        val workRequest = androidx.work.OneTimeWorkRequestBuilder<MidnightResetWorker>()
            .build()

        androidx.work.WorkManager.getInstance(context).enqueue(workRequest)

        // Schedule the next midnight alarm
        scheduleNextAlarm(context)
    }

    companion object {
        private const val ALARM_REQUEST_CODE = 1001

        fun scheduleNextAlarm(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

            val midnight = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.DAY_OF_YEAR, 1)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST_CODE,
                Intent(context, MidnightResetReceiver::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                midnight.timeInMillis,
                pendingIntent
            )

            AppLogger.d("Next midnight alarm scheduled")
        }
    }
}