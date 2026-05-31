package com.naval.dopara.data.model

/**
 * Domain model representing the current timer state for UI display.
 */
data class TimerState(
    val totalTimeMillis: Long,
    val elapsedTimeMillis: Long,
    val remainingTimeMillis: Long,
    val isPaused: Boolean,
    val isExpired: Boolean
) {
    /**
     * Returns the progress fraction (0.0 to 1.0) of elapsed time.
     */
    val progressFraction: Float
        get() = if (totalTimeMillis > 0) {
            (elapsedTimeMillis.toFloat() / totalTimeMillis.toFloat()).coerceIn(0f, 1f)
        } else 0f

    /**
     * Returns the remaining fraction (1.0 to 0.0).
     */
    val remainingFraction: Float
        get() = 1f - progressFraction

    /**
     * Returns a color based on remaining time:
     * > 50% = Green, 20-50% = Yellow, < 20% = Red.
     */
    val statusColor: Int
        get() = when {
            remainingFraction > 0.50f -> 0xFF4CAF50.toInt() // Green
            remainingFraction > 0.20f -> 0xFFFFC107.toInt() // Yellow
            else -> 0xFFF44336.toInt()                      // Red
        }

    companion object {
        val NotConfigured = TimerState(0, 0, 0, false, false)
        val Expired = TimerState(0, 0, 0, false, true)
    }
}