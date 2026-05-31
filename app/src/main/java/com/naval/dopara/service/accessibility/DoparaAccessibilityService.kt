package com.naval.dopara.service.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.dopara.data.repository.AppBlockingRepository
import com.dopara.ui.overtime.OvertimeActivity
import com.dopara.util.common.AppLogger
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Accessibility Service that detects app launches and blocks restricted apps
 * when the daily time limit has been exceeded.
 */
@AndroidEntryPoint
class DoparaAccessibilityService : AccessibilityService() {

    @Inject lateinit var appBlockingRepository: AppBlockingRepository

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var currentPackage: String? = null

    override fun onServiceConnected() {
        super.onServiceConnected()

        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS or
                    AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
            notificationTimeout = 100 // ms
        }
        serviceInfo = info

        AppLogger.d("DoparaAccessibilityService connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val packageName = event.packageName?.toString() ?: return
        if (packageName == currentPackage) return
        currentPackage = packageName

        // Don't block our own app
        if (packageName == packageName) return

        scope.launch {
            try {
                val shouldBlock = appBlockingRepository.shouldBlockApp(packageName)
                if (shouldBlock) {
                    blockApp(packageName)
                }
            } catch (e: Exception) {
                AppLogger.e("Error checking app block status", e)
            }
        }
    }

    private fun blockApp(packageName: String) {
        AppLogger.d("Blocking app: $packageName")

        // Launch overtime overlay activity
        val intent = Intent(this, OvertimeActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra("blocked_package", packageName)
        }
        startActivity(intent)

        // Navigate to home screen
        performGlobalAction(GLOBAL_ACTION_HOME)
    }

    override fun onInterrupt() {
        AppLogger.d("DoparaAccessibilityService interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        AppLogger.d("DoparaAccessibilityService destroyed")
    }
}