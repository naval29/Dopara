package com.naval.dopara

import com.dopara.data.model.FaceScanResult
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for app blocking logic.
 */
class BlockingLogicTest {

    @Test
    fun `FaceScanResult Verified is correct type`() {
        val result: FaceScanResult = FaceScanResult.Verified(0.85f)
        assertTrue(result.isVerified())
        assertTrue(result is FaceScanResult.Verified)
    }

    @Test
    fun `FaceScanResult NotVerified has correct confidence`() {
        val result = FaceScanResult.NotVerified(0.50f) as FaceScanResult.NotVerified
        assertEquals(0.50f, result.confidenceScore)
    }

    @Test
    fun `FaceScanResult NoDataStored is not verified`() {
        assertFalse(FaceScanResult.NoDataStored.isVerified())
    }

    @Test
    fun `FaceScanResult FaceNotDetected is not verified`() {
        assertFalse(FaceScanResult.FaceNotDetected.isVerified())
    }

    @Test
    fun `TimerState expired detection`() {
        val notExpired = TimerState(1000, 500, 500, false, false)
        assertFalse(notExpired.isExpired)

        val expired = TimerState(1000, 1000, 0, false, true)
        assertTrue(expired.isExpired)

        val overExpired = TimerState(1000, 1500, 0, false, true)
        assertTrue(overExpired.isExpired)
    }
}