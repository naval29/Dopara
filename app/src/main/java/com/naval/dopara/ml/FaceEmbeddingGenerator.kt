package com.naval.dopara.ml

import android.graphics.Bitmap
import android.graphics.PointF
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceLandmark
import com.dopara.util.common.AppLogger
import com.dopara.util.common.Constants
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt

/**
 * Generates 128-dimensional face embedding vectors from ML Kit face landmarks.
 *
 * The embedding is created by extracting and normalizing facial landmark positions
 * (eyes, nose, mouth) and computing distances/angles between them.
 * This produces a compact vector representation suitable for cosine similarity comparison.
 */
@Singleton
class FaceEmbeddingGenerator @Inject constructor(
    private val faceDetectionManager: FaceDetectionManager
) {

    /**
     * Generates a 128-dimensional embedding vector from a face image.
     *
     * @param bitmap The face image.
     * @return FloatArray of size 128 representing the face embedding.
     * @throws FaceNotFoundException if no face is detected in the image.
     */
    suspend fun generateEmbedding(bitmap: Bitmap): FloatArray {
        val face = faceDetectionManager.detectFace(bitmap)
            ?: throw FaceNotFoundException("No face detected in image")

        // Extract landmark positions
        val landmarks = extractLandmarks(face)

        // Generate normalized 128-dimensional vector
        return normalizeToEmbedding(landmarks)
    }

    /**
     * Extracts key facial landmark positions from a detected face.
     */
    private fun extractLandmarks(face: Face): Map<Int, PointF> {
        val landmarks = mutableMapOf<Int, PointF>()

        // Major landmarks for embedding generation
        val landmarkTypes = listOf(
            FaceLandmark.LEFT_EYE,
            FaceLandmark.RIGHT_EYE,
            FaceLandmark.NOSE_BASE,
            FaceLandmark.LEFT_MOUTH,
            FaceLandmark.RIGHT_MOUTH,
            FaceLandmark.LEFT_EAR,
            FaceLandmark.RIGHT_EAR,
            FaceLandmark.LEFT_CHEEK,
            FaceLandmark.RIGHT_CHEEK,
            FaceLandmark.NOSE_TIP
        )

        for (type in landmarkTypes) {
            face.getLandmark(type)?.position?.let { position ->
                landmarks[type] = position
            }
        }

        // Also add contour points for more dimensionality
        val contours = listOf(
            face.getContour(Face.FACE_CONTOUR),
            face.getContour(Face.LEFT_EYEBROW_TOP),
            face.getContour(Face.RIGHT_EYEBROW_TOP),
            face.getContour(Face.UPPER_LIP_TOP),
            face.getContour(Face.LOWER_LIP_BOTTOM)
        )

        var contourIndex = 100 // Start at offset to avoid collision with landmark type IDs
        for (contour in contours) {
            contour?.points?.forEachIndexed { i, point ->
                if (i % 3 == 0) { // Sample every 3rd point to avoid too many
                    landmarks[contourIndex++] = point
                }
            }
        }

        AppLogger.d("Extracted ${landmarks.size} landmarks/contour points")
        return landmarks
    }

    /**
     * Normalizes landmark positions into a 128-dimensional embedding vector.
     *
     * The approach:
     * 1. Compute pair-wise distances and angles between key landmarks
     * 2. Normalize all values to [0,1] range
     * 3. Pad/truncate to exactly 128 dimensions
     * 4. Normalize the entire vector to unit length
     */
    private fun normalizeToEmbedding(landmarks: Map<Int, PointF>): FloatArray {
        val embedding = FloatArray(Constants.FACE_EMBEDDING_SIZE) { 0f }

        if (landmarks.isEmpty()) return embedding

        val points = landmarks.values.toList()
        val imageWidth = 640f // Approximate reference width for normalization
        val imageHeight = 480f

        var index = 0

        // Fill embedding with normalized coordinates
        for (i in points.indices) {
            if (index >= Constants.FACE_EMBEDDING_SIZE - 1) break

            val point = points[i]
            // Normalize by image dimensions
            embedding[index] = point.x / imageWidth
            index++
            if (index < Constants.FACE_EMBEDDING_SIZE) {
                embedding[index] = point.y / imageHeight
                index++
            }
        }

        // If we still have space, add pair-wise distances between points
        if (index < Constants.FACE_EMBEDDING_SIZE - 1) {
            for (i in 0 until minOf(points.size - 1, 20)) {
                if (index >= Constants.FACE_EMBEDDING_SIZE - 1) break

                val p1 = points[i]
                val p2 = points[i + 1]

                val dx = (p2.x - p1.x) / imageWidth
                val dy = (p2.y - p1.y) / imageHeight
                val distance = sqrt((dx * dx + dy * dy).toDouble()).toFloat()

                embedding[index] = distance
                index++
            }
        }

        // Normalize the entire vector to unit length (L2 normalization)
        val magnitude = sqrt(embedding.sumOf { (it * it).toDouble() }.toFloat())
        if (magnitude > 0f) {
            for (i in embedding.indices) {
                embedding[i] /= magnitude
            }
        }

        return embedding
    }
}

/**
 * Exception thrown when no face is detected during embedding generation.
 */
class FaceNotFoundException(message: String) : Exception(message)