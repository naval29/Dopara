package com.naval.dopara.util.common

/**
 * Centralized constants for the entire Dopara application.
 */
object Constants {

    // ================================================================
    // Timer Actions (Intent extras and broadcasts)
    // ================================================================
    const val ACTION_START_TIMER = "com.dopara.START_TIMER"
    const val ACTION_PAUSE_TIMER = "com.dopara.PAUSE_TIMER"
    const val ACTION_RESUME_TIMER = "com.dopara.RESUME_TIMER"
    const val ACTION_STOP_TIMER = "com.dopara.STOP_TIMER"
    const val ACTION_TIMER_EXPIRED = "com.dopara.TIMER_EXPIRED"
    const val ACTION_TIMER_RESET = "com.dopara.TIMER_RESET"
    const val EXTRA_BLOCKED_PACKAGE = "blocked_package"

    // ================================================================
    // Notification IDs
    // ================================================================
    const val NOTIFICATION_ID_TIMER = 1001
    const val NOTIFICATION_ID_FACE_ALERT = 2001
    const val NOTIFICATION_ID_OVERTIME = 2002
    const val NOTIFICATION_ID_TIMER_RESET = 3001

    // ================================================================
    // Notification Channels
    // ================================================================
    const val CHANNEL_TIMER = "timer_channel"
    const val CHANNEL_ALERTS = "alerts_channel"
    const val CHANNEL_GENERAL = "general_channel"

    // ================================================================
    // WorkManager Names
    // ================================================================
    const val WORK_PERIODIC_FACE_SCAN = "periodic_face_scan"
    const val WORK_MIDNIGHT_RESET = "midnight_reset"
    const val WORK_USAGE_STATS = "usage_stats"
    const val WORK_CLEANUP = "cleanup"

    // ================================================================
    // Face Recognition
    // ================================================================
    const val SIMILARITY_THRESHOLD = 0.75f
    const val FACE_CONFIDENCE_MIN = 0.8f
    const val FACE_EMBEDDING_SIZE = 128
    const val FACE_CAPTURE_ANGLE_COUNT = 5
    const val FACE_SCAN_INTERVAL_SECONDS = 30L

    // ================================================================
    // Face Capture Angles
    // ================================================================
    const val ANGLE_FRONT = "FRONT"
    const val ANGLE_LEFT = "LEFT"
    const val ANGLE_RIGHT = "RIGHT"
    const val ANGLE_UP = "UP"
    const val ANGLE_DOWN = "DOWN"

    val CAPTURE_ANGLES = listOf(ANGLE_FRONT, ANGLE_LEFT, ANGLE_RIGHT, ANGLE_UP, ANGLE_DOWN)

    // ================================================================
    // Face Scan Types
    // ================================================================
    const val SCAN_TYPE_INITIAL = "INITIAL"
    const val SCAN_TYPE_PERIODIC = "PERIODIC"
    const val SCAN_TYPE_MANUAL = "MANUAL"

    // ================================================================
    // Timer Limits
    // ================================================================
    const val TIMER_MIN_MINUTES = 15L
    const val TIMER_MAX_MINUTES = 720L // 12 hours
    const val TIMER_DEFAULT_MINUTES = 60L

    // ================================================================
    // Timer Colors
    // ================================================================
    const val TIMER_COLOR_GREEN = 0xFF4CAF50.toInt()
    const val TIMER_COLOR_YELLOW = 0xFFFFC107.toInt()
    const val TIMER_COLOR_RED = 0xFFF44336.toInt()

    // ================================================================
    // Percentage Thresholds
    // ================================================================
    const val PERCENT_THRESHOLD_YELLOW = 0.50f
    const val PERCENT_THRESHOLD_RED = 0.20f

    // ================================================================
    // Emergency Unlock
    // ================================================================
    const val EMERGENCY_UNLOCK_DURATION_MINUTES = 15L

    // ================================================================
    // Date Formats
    // ================================================================
    const val DATE_FORMAT_SESSION = "yyyy-MM-dd"
    const val DATE_FORMAT_DISPLAY = "MMM dd, yyyy"
    const val TIME_FORMAT_DISPLAY = "HH:mm:ss"

    // ================================================================
    // SharedPreferences Keys
    // ================================================================
    const val PREF_NAME = "dopara_preferences"
    const val PREF_ENCRYPTED_NAME = "dopara_encrypted_preferences"
    const val KEY_SETUP_COMPLETED = "setup_completed"
    const val KEY_LAST_SETUP_STEP = "last_setup_step"
    const val KEY_EMERGENCY_UNLOCK_UNTIL = "emergency_unlock_until"
    const val KEY_LAST_FACE_SCAN_TIME = "last_face_scan_time"

    // ================================================================
    // Camera
    // ================================================================
    const val CAMERA_PREVIEW_WIDTH = 640
    const val CAMERA_PREVIEW_HEIGHT = 480
    const val CAMERA_BACKGROUND_WIDTH = 320
    const val CAMERA_BACKGROUND_HEIGHT = 240

    // ================================================================
    // Database
    // ================================================================
    const val DB_NAME = "dopara_database"
    const val DB_VERSION = 1
    const val CLEANUP_DAYS_OLD = 30

    // ================================================================
    // Navigation
    // ================================================================
    const val NAV_HOME = "home"
    const val NAV_BLOCKED_APPS = "blocked_apps"
    const val NAV_STATS = "stats"
    const val NAV_SETTINGS = "settings"

    // ================================================================
    // Splash
    // ================================================================
    const val SPLASH_DURATION_MS = 1500L
}