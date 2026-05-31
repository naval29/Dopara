package com.naval.dopara.data.local.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for storing face embedding data.
 */
@Entity(tableName = "face_data")
data class FaceDataEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "embedding_vector")
    val embeddingVector: FloatArray,

    @ColumnInfo(name = "capture_angle")
    val captureAngle: String, // "FRONT", "LEFT", "RIGHT", "UP", "DOWN"

    @ColumnInfo(name = "confidence_score")
    val confidenceScore: Float,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is FaceDataEntity) return false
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