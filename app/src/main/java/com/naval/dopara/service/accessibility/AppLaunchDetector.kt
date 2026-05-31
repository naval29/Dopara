package com.naval.dopara.service.accessibility

import android.view.accessibility.AccessibilityEvent

/**
 * Extracts and identifies app launch events from AccessibilityEvents.
 */
object AppLaunchDetector {

    /**
     * Extracts the package name from an AccessibilityEvent.
     */
    fun extractPackageName(event: AccessibilityEvent?): String? {
        return event?.packageName?.toString()
    }

    /**
     * Determines if an event represents a new app being opened.
     */
    fun isAppLaunchEvent(event: AccessibilityEvent?): Boolean {
        return event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
                event.packageName != null
    }
}