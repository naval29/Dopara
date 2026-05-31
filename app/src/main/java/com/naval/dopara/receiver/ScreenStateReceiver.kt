package com.naval.dopara.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.dopara.data.model.FaceScanResult
import com.dopara.data.repository.TimerRepository
import com.dopara.service.camera.FaceScanService
import com.dopara.util.common.AppLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Receiver that detects screen on/off events.
 * On screen ON: performs a face scan and resumes the timer.
 * On screen OFF: optionally pauses the timer.
 *
 * NOTE: BroadcastReceivers cannot use Hilt injection directly.
 * This receiver is registered programmatically via ScreenStateMonitorService,
 * which provides the dependencies via a factory or manual injection.
 */
class ScreenStateReceiver : BroadcastReceiver() {

    // Set by ScreenStateMonitorService before registration
    var faceScanService: FaceScanService? = null
    var timerRepository: TimerRepository? = null

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_SCREEN_ON -> {
                AppLogger.d("Screen turned ON")
                handleScreenOn()
            }
            Intent.ACTION_SCREEN_OFF -> {
                AppLogger.d("Screen turned OFF")
                handleScreenOff()
            }
        }
    }

    private fun handleScreenOn() {
        val scanService = faceScanService ?: return
        val timerRepo = timerRepository ?: return

        scope.launch {
            try {
                val result = scanService.scanFace()
                when (result) {
                    is FaceScanResult.Verified -> {
                        timerRepo.resumeTimer()
                        AppLogger.d("Screen on: face verified, timer resumed")
                    }
                    else -> {
                        AppLogger.w("Screen on: face verification failed: $result")
                    }
                }
            } catch (e: Exception) {
                AppLogger.e("Screen on handling error", e)
            }
        }
    }

    private fun handleScreenOff() {
        val timerRepo = timerRepository ?: return

        scope.launch {
            try {
                timerRepo.pauseTimer()
                AppLogger.d("Screen off: timer paused")
            } catch (e: Exception) {
                AppLogger.e("Screen off handling error", e)
            }
        }
    }
}