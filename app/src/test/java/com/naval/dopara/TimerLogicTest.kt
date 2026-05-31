package com.naval.dopara

import com.dopara.data.model.TimerState
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for timer state logic.
 */
class TimerLogicTest {

    @Test
    fun `TimerState progressFraction with full time`() {
        val state = TimerState(
            totalTimeMillis = 3600000, // 1 hour
            elapsedTimeMillis = 0,
            remainingTimeMillis = 3600000,
            isPaused = false,
            isExpired = false
        )
        assertEquals(0.0f, state.progressFraction)
        assertEquals(1.0f, state.remainingFraction)
    }

    @Test
    fun `TimerState progressFraction at half time`() {
        val state = TimerState(
            totalTimeMillis = 3600000,
            elapsedTimeMillis = 1800000,
            remainingTimeMillis = 1800000,
            isPaused = false,
            isExpired = false
        )
        assertEquals(0.5f, state.progressFraction)
        assertEquals(0.5f, state.remainingFraction)
    }

    @Test
    fun `TimerState progressFraction when expired`() {
        val state = TimerState(
            totalTimeMillis = 3600000,
            elapsedTimeMillis = 4000000,
            remainingTimeMillis = 0,
            isPaused = false,
            isExpired = true
        )
        assertEquals(1.0f, state.progressFraction)
        assertEquals(0.0f, state.remainingFraction)
    }

    @Test
    fun `TimerState statusColor transitions`() {
        val green = TimerState(1000, 100, 900, false, false).statusColor
        val yellow = TimerState(1000, 600, 400, false, false).statusColor
        val red = TimerState(1000, 900, 100, false, false).statusColor

        assertEquals(0xFF4CAF50.toInt(), green)
        assertEquals(0xFFFFC107.toInt(), yellow)
        assertEquals(0xFFF44336.toInt(), red)
    }

    @Test
    fun `TimerState NotConfigured has zero values`() {
        assertEquals(0L, TimerState.NotConfigured.totalTimeMillis)
        assertEquals(false, TimerState.NotConfigured.isExpired)
    }
}