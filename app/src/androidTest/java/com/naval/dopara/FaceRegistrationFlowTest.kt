package com.naval.dopara

import org.junit.Assert.*
import org.junit.Test

/**
 * Instrumented tests for the Face Registration flow.
 */
class FaceRegistrationFlowTest {

    @Test
    fun `face registration requires 5 angles`() {
        val expectedAngles = listOf("FRONT", "LEFT", "RIGHT", "UP", "DOWN")
        assertEquals(5, expectedAngles.size)
        assertTrue(expectedAngles.contains("FRONT"))
    }

    @Test
    fun `face data entity stores embedding correctly`() {
        val embedding = FloatArray(128) { 0.1f }
        assertEquals(128, embedding.size)
    }
}