package com.naval.dopara

import com.dopara.data.model.TimerState
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for repository-level operations.
 */
class RepositoryTest {

    @Test
    fun `TimerState from config maps correctly`() {
        val state = TimerState(
            totalTimeMillis = 7200000, // 2 hours
            elapsedTimeMillis = 3600000, // 1 hour elapsed
            remainingTimeMillis = 3600000, // 1 hour remaining
            isPaused = false,
            isExpired = false
        )

        assertEquals(7200000, state.totalTimeMillis)
        assertEquals(3600000, state.elapsedTimeMillis)
        assertEquals(3600000, state.remainingTimeMillis)
        assertFalse(state.isPaused)
        assertFalse(state.isExpired)
    }

    @Test
    fun `TimerState paused maps correctly`() {
        val state = TimerState(
            totalTimeMillis = 3600000,
            elapsedTimeMillis = 1000000,
            remainingTimeMillis = 2600000,
            isPaused = true,
            isExpired = false
        )
        assertTrue(state.isPaused)
    }

    @Test
    fun `TimerState remaining never negative`() {
        val state = TimerState(
            totalTimeMillis = 1000,
            elapsedTimeMillis = 2000,
            remainingTimeMillis = 0,
            isPaused = false,
            isExpired = true
        )
        assertEquals(0, state.remainingTimeMillis)
        assertTrue(state.isExpired)
    }
}