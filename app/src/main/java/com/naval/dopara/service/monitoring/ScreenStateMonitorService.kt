package com.naval.dopara.service.monitoring

import android.app.Service
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import com.dopara.receiver.ScreenStateReceiver
import com.dopara.util.common.AppLogger
import dagger.hilt.android.AndroidEntryPoint

/**
 * Service that monitors screen state (on/off) by managing a ScreenStateReceiver.
 * Keeps the receiver registered for the duration of this service.
 */
@AndroidEntryPoint
class ScreenStateMonitorService : Service() {

    private var screenStateReceiver: ScreenStateReceiver? = null

    override fun onCreate() {
        super.onCreate()
        AppLogger.d("ScreenStateMonitorService created")

        screenStateReceiver = ScreenStateReceiver()
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        }
        registerReceiver(screenStateReceiver, filter)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        screenStateReceiver?.let {
            try {
                unregisterReceiver(it)
            } catch (e: Exception) {
                AppLogger.e("Error unregistering ScreenStateReceiver", e)
            }
        }
        screenStateReceiver = null
        AppLogger.d("ScreenStateMonitorService destroyed")
        super.onDestroy()
    }
}