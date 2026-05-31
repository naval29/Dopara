package com.naval.dopara

import com.dopara.data.model.FaceScanResult
import com.dopara.data.model.TimerState
import com.dopara.data.repository.TimerRepository
import com.dopara.ml.FaceComparator
import com.dopara.ml.FaceEmbeddingGenerator
import com.dopara.ml.FaceNotFoundException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for the face recognition subsystem.
 */
class FaceRecognitionTest {

    @Test
    fun `face comparator cosine similarity identical vectors returns 1`() {
        val comparator = FaceComparator()
        val vec1 = FloatArray(128) { 0.1f }
        val vec2 = FloatArray(128) { 0.1f }

        val similarity = comparator.calculateSimilarity(vec1, vec2)
        assertEquals(1.0f, similarity, 0.01f)
    }

    @Test
    fun `face comparator cosine similarity orthogonal vectors returns 0`() {
        val comparator = FaceComparator()
        val vec1 = FloatArray(128) { i -> if (i < 64) 1f else 0f }
        val vec2 = FloatArray(128) { i -> if (i < 64) 0f else 1f }

        val similarity = comparator.calculateSimilarity(vec1, vec2)
        assertEquals(0.0f, similarity, 0.01f)
    }

    @Test
    fun `face comparator isMatch with threshold`() {
        val comparator = FaceComparator()
        assertTrue(comparator.isMatch(0.80f, 0.75f))
        assertFalse(comparator.isMatch(0.70f, 0.75f))
        assertTrue(comparator.isMatch(0.75f, 0.75f))
    }

    @Test
    fun `face comparator dim mismatch throws exception`() {
        val comparator = FaceComparator()
        val vec1 = FloatArray(128) { 0.1f }
        val vec2 = FloatArray(64) { 0.1f }

        assertThrows(IllegalArgumentException::class.java) {
            comparator.calculateSimilarity(vec1, vec2)
        }
    }
}