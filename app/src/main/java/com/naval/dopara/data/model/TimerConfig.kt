package com.naval.dopara.data.model

/**
 * Domain model for timer configuration.
 */
data class TimerConfig(
    val id: Int = 1, // Single row
    val dailyLimitMillis: Long,
    val elapsedTimeMillis: Long = 0L,
    val isPaused: Boolean = false,
    val timerStartTime: Long? = null,
    val lastResetTime: Long = System.currentTimeMillis(),
    val autoResetHour: Int = 0 // Midnight (hour of day)
) {
    /**
     * Calculates remaining time in milliseconds.
     */
    val remainingTimeMillis: Long
        get() = (dailyLimitMillis - elapsedTimeMillis).coerceAtLeast(0L)

    /**
     * Returns true if the timer has expired.
     */
    val isExpired: Boolean
        get() = elapsedTimeMillis >= dailyLimitMillis

    /**
     * Returns the elapsed time as a fraction (0.0 - 1.0).
     */
    val progressFraction: Float
        get() = if (dailyLimitMillis > 0) {
            (elapsedTimeMillis.toFloat() / dailyLimitMillis.toFloat()).coerceIn(0f, 1f)
        } else 0f

    /**
     * Returns the remaining time as a fraction (1.0 - 0.0).
     */
    val remainingFraction: Float
        get() = 1f - progressFraction
}