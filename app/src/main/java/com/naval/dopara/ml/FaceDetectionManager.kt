package com.naval.dopara.ml

import android.content.Context
import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.dopara.util.common.AppLogger
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * Wraps ML Kit Face Detection API for face detection and liveness checks.
 */
@Singleton
class FaceDetectionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val detector: FaceDetector by lazy {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setContourMode(FaceDetectorOptions.CONTOUR_MODE_ALL)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .setMinFaceSize(0.15f)
            .enableTracking()
            .build()

        FaceDetection.getClient(options)
    }

    /**
     * Detects faces in a bitmap image.
     *
     * @param bitmap The input image.
     * @return The first detected [Face], or null if no face is found.
     */
    suspend fun detectFace(bitmap: Bitmap): Face? = suspendCancellableCoroutine { continuation ->
        val image = InputImage.fromBitmap(bitmap, 0)

        detector.process(image)
            .addOnSuccessListener { faces ->
                val firstFace = faces.firstOrNull()
                if (continuation.isActive) {
                    continuation.resume(firstFace)
                }
            }
            .addOnFailureListener { e ->
                AppLogger.e("Face detection failed", e)
                if (continuation.isActive) {
                    continuation.resume(null)
                }
            }
    }

    /**
     * Detects all faces in a bitmap image.
     *
     * @param bitmap The input image.
     * @return List of all detected faces.
     */
    suspend fun detectAllFaces(bitmap: Bitmap): List<Face> = suspendCancellableCoroutine { cont ->
        val image = InputImage.fromBitmap(bitmap, 0)

        detector.process(image)
            .addOnSuccessListener { faces ->
                if (cont.isActive) cont.resume(faces)
            }
            .addOnFailureListener { e ->
                AppLogger.e("Face detection failed", e)
                if (cont.isActive) cont.resume(emptyList())
            }
    }

    /**
     * Performs a basic liveness check on a detected face.
     * Checks eye-open probabilities to detect photo spoofing attempts.
     *
     * @param face The detected face from ML Kit.
     * @return True if the face appears to be live (not a photo).
     */
    fun detectLiveness(face: Face): Boolean {
        val leftEyeOpen = face.leftEyeOpenProbability ?: 0f
        val rightEyeOpen = face.rightEyeOpenProbability ?: 0f

        // Both eyes should show some probability of being open
        val eyesLikelyOpen = leftEyeOpen > 0.1f && rightEyeOpen > 0.1f

        // Check that we have at least some facial landmarks detected
        val hasLandmarks = face.allLandmarks.isNotEmpty()

        AppLogger.d("Liveness check: leftEye=$leftEyeOpen, rightEye=$rightEyeOpen, " +
                "hasLandmarks=$hasLandmarks, isLive=${eyesLikelyOpen && hasLandmarks}")

        return eyesLikelyOpen && hasLandmarks
    }

    /**
     * Returns the total number of faces detected in the image.
     */
    suspend fun getFaceCount(bitmap: Bitmap): Int = suspendCancellableCoroutine { cont ->
        val image = InputImage.fromBitmap(bitmap, 0)

        detector.process(image)
            .addOnSuccessListener { faces ->
                if (cont.isActive) cont.resume(faces.size)
            }
            .addOnFailureListener {
                if (cont.isActive) cont.resume(0)
            }
    }

    /**
     * Closes the detector and releases resources.
     */
    fun close() {
        detector.close()
    }
}