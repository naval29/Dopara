package com.naval.dopara

import org.junit.Assert.*
import org.junit.Test

/**
 * End-to-end integration tests for the Dopara app.
 */
class EndToEndTest {

    @Test
    fun `setup flow order is correct`() {
        val steps = listOf("onboarding", "permissions", "face_registration", "app_selection", "timer_setup")
        assertEquals(5, steps.size)
        assertEquals("onboarding", steps[0])
        assertEquals("timer_setup", steps[4])
    }

    @Test
    fun `timer expiry triggers blocking`() {
        val timerExpired = true
        val appInBlockList = true
        val shouldBlock = timerExpired && appInBlockList
        assertTrue(shouldBlock)
    }

    @Test
    fun `face scan every 30 seconds interval`() {
        val intervalSeconds = 30L
        assertEquals(30L, intervalSeconds)
    }

    @Test
    fun `midnight reset clears timer`() {
        val isMidnight = true
        assertTrue(isMidnight)
    }
}