package com.naval.dopara.ml

import com.dopara.util.common.Constants
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt

/**
 * Compares face embedding vectors using cosine similarity.
 */
@Singleton
class FaceComparator @Inject constructor() {

    /**
     * Calculates the cosine similarity between two embedding vectors.
     *
     * Cosine similarity = (A · B) / (||A|| * ||B||)
     * Ranges from -1.0 (opposite) to 1.0 (identical).
     *
     * @param embedding1 First 128-dimensional embedding vector.
     * @param embedding2 Second 128-dimensional embedding vector.
     * @return Cosine similarity value between -1.0 and 1.0.
     */
    fun calculateSimilarity(embedding1: FloatArray, embedding2: FloatArray): Float {
        require(embedding1.size == embedding2.size) {
            "Embeddings must have same dimensions: ${embedding1.size} vs ${embedding2.size}"
        }

        // Dot product: sum(A[i] * B[i])
        val dotProduct = embedding1.zip(embedding2) { a, b -> a * b }.sum()

        // Magnitudes
        val magnitude1 = sqrt(embedding1.sumOf { (it * it).toDouble() }.toFloat())
        val magnitude2 = sqrt(embedding2.sumOf { (it * it).toDouble() }.toFloat())

        // Avoid division by zero
        if (magnitude1 == 0f || magnitude2 == 0f) {
            return 0f
        }

        return dotProduct / (magnitude1 * magnitude2)
    }

    /**
     * Checks if two embeddings match based on the similarity threshold.
     *
     * @param similarity Cosine similarity value.
     * @param threshold Match threshold (default: 0.75 from Constants).
     * @return True if the similarity meets or exceeds the threshold.
     */
    fun isMatch(
        similarity: Float,
        threshold: Float = Constants.SIMILARITY_THRESHOLD
    ): Boolean {
        return similarity >= threshold
    }

    /**
     * Returns a confidence rating (0.0 - 1.0) scaled from the raw similarity.
     * This maps the cosine similarity [-1, 1] to [0, 1] with a sigmoid-like curve.
     */
    fun similarityToConfidence(similarity: Float): Float {
        // Clamp and scale: map [-1, 1] -> [0, 1]
        return ((similarity + 1f) / 2f).coerceIn(0f, 1f)
    }
}