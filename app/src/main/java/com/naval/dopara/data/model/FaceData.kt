package com.naval.dopara.data.model

/**
 * Domain model representing stored face data with embeddings.
 */
data class FaceData(
    val id: Long = 0,
    val embeddingVector: FloatArray, // 128-dimensional vector
    val captureAngle: String,        // "FRONT", "LEFT", "RIGHT", "UP", "DOWN"
    val confidenceScore: Float,
    val createdAt: Long = System.currentTimeMillis()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is FaceData) return false
        if (id != other.id) return false
        if (captureAngle != other.captureAngle) return false
        if (confidenceScore != other.confidenceScore) return false
        if (!embeddingVector.contentEquals(other.embeddingVector)) return false
        return true
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + embeddingVector.contentHashCode()
        result = 31 * result + captureAngle.hashCode()
        result = 31 * result + confidenceScore.hashCode()
        return result
    }
}