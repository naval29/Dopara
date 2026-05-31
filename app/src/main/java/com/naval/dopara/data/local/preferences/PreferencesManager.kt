package com.naval.dopara.data.local.preferences

import android.content.Context
import android.content.SharedPreferences
import com.dopara.util.common.Constants

/**
 * Manages non-sensitive app preferences using SharedPreferences.
 */
class PreferencesManager(context: Context) {

    private val preferences: SharedPreferences =
        context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)

    // ================================================================
    // Setup Status
    // ================================================================
    var isSetupCompleted: Boolean
        get() = preferences.getBoolean(Constants.KEY_SETUP_COMPLETED, false)
        set(value) = preferences.edit().putBoolean(Constants.KEY_SETUP_COMPLETED, value).apply()

    var lastSetupStep: Int
        get() = preferences.getInt(Constants.KEY_LAST_SETUP_STEP, 0)
        set(value) = preferences.edit().putInt(Constants.KEY_LAST_SETUP_STEP, value).apply()

    // ================================================================
    // Emergency Unlock
    // ================================================================
    var emergencyUnlockUntil: Long
        get() = preferences.getLong(Constants.KEY_EMERGENCY_UNLOCK_UNTIL, 0L)
        set(value) = preferences.edit().putLong(Constants.KEY_EMERGENCY_UNLOCK_UNTIL, value).apply()

    fun isEmergencyUnlockActive(): Boolean {
        return System.currentTimeMillis() < emergencyUnlockUntil
    }

    // ================================================================
    // Face Scan
    // ================================================================
    var lastFaceScanTime: Long
        get() = preferences.getLong(Constants.KEY_LAST_FACE_SCAN_TIME, 0L)
        set(value) = preferences.edit().putLong(Constants.KEY_LAST_FACE_SCAN_TIME, value).apply()

    // ================================================================
    // Clear
    // ================================================================
    fun clearAll() {
        preferences.edit().clear().apply()
    }
}