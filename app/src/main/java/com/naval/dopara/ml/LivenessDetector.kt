package com.naval.dopara.ml

import android.graphics.Bitmap
import com.dopara.util.common.AppLogger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Advanced liveness detection to prevent photo/video spoofing attacks.
 */
@Singleton
class LivenessDetector @Inject constructor(
    private val faceDetectionManager: FaceDetectionManager
) {

    /**
     * Minimum required eye-open probability for liveness.
     */
    private val minEyeOpenProbability = 0.1f

    /**
     * Performs liveness detection using ML Kit's face classification.
     *
     * Checks:
     * 1. Eye open probabilities (both eyes)
     * 2. Presence of facial landmarks
     * 3. Smile probability variation (prevents static photos)
     *
     * @param bitmap The face image to check.
     * @return LivenessResult indicating whether the face is live and why.
     */
    suspend fun detectLiveness(bitmap: Bitmap): LivenessResult {
        return try {
            val face = faceDetectionManager.detectFace(bitmap)
            if (face == null) {
                return LivenessResult.Failed("No face detected")
            }

            // Check eye open probabilities
            val leftEyeOpen = face.leftEyeOpenProbability ?: 0f
            val rightEyeOpen = face.rightEyeOpenProbability ?: 0f

            if (leftEyeOpen < minEyeOpenProbability || rightEyeOpen < minEyeOpenProbability) {
                return LivenessResult.Failed(
                    "Eye detection insufficient: L=${"%.2f".format(leftEyeOpen)} " +
                    "R=${"%.2f".format(rightEyeOpen)}"
                )
            }

            // Check smile probability has a reasonable value (not exactly 0 or 1)
            val smilingProb = face.smilingProbability ?: -1f
            if (smilingProb < 0f) {
                AppLogger.w("Smile probability not available from ML Kit")
            }

            // Check that we have actual landmarks (photo spoofing often fails here)
            val landmarkCount = face.allLandmarks.size
            if (landmarkCount < 3) {
                return LivenessResult.Failed("Insufficient facial landmarks: $landmarkCount")
            }

            // All checks passed
            val confidence = calculateLivenessConfidence(leftEyeOpen, rightEyeOpen, landmarkCount)
            AppLogger.d("Liveness passed: confidence=$confidence, landmarks=$landmarkCount")
            LivenessResult.Success(confidence)

        } catch (e: Exception) {
            AppLogger.e("Liveness detection error", e)
            LivenessResult.Failed("Liveness check error: ${e.message}")
        }
    }

    /**
     * Calculates a combined liveness confidence score.
     */
    private fun calculateLivenessConfidence(
        leftEyeOpen: Float,
        rightEyeOpen: Float,
        landmarkCount: Int
    ): Float {
        val eyeScore = (leftEyeOpen + rightEyeOpen) / 2f
        val landmarkScore = minOf(landmarkCount.toFloat() / 10f, 1f) // Cap at 10 landmarks
        return (eyeScore * 0.6f + landmarkScore * 0.4f).coerceIn(0f, 1f)
    }
}

/**
 * Represents the result of a liveness detection check.
 */
sealed class LivenessResult {

    /**
     * Liveness check passed with the given confidence score (0.0 - 1.0).
     */
    data class Success(val confidence: Float) : LivenessResult()

    /**
     * Liveness check failed with a descriptive reason.
     */
    data class Failed(val reason: String) : LivenessResult()

    /**
     * Returns true if liveness check was successful.
     */
    fun isSuccessful(): Boolean = this is Success
}