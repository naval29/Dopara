package com.naval.dopara.domain.usecase.face

import android.graphics.Bitmap
import com.dopara.data.repository.FaceRecognitionRepository
import com.dopara.ml.FaceDetectionManager
import com.dopara.util.common.AppLogger
import javax.inject.Inject

/**
 * Use case for registering a user's face with 5 different angles.
 */
class RegisterFaceUseCase @Inject constructor(
    private val repository: FaceRecognitionRepository,
    private val faceDetectionManager: FaceDetectionManager
) {

    /**
     * Registers face embeddings from 5 captured images.
     *
     * @param images List of 5 bitmaps at different angles.
     * @return Result indicating success or failure with error details.
     */
    suspend operator fun invoke(images: List<Bitmap>): Result<Unit> {
        if (images.size != 5) {
            return Result.failure(IllegalArgumentException(
                "Exactly 5 images required, got ${images.size}"
            ))
        }

        // Validate each image has a detectable face
        for ((index, bitmap) in images.withIndex()) {
            val face = faceDetectionManager.detectFace(bitmap)
            if (face == null) {
                return Result.failure(
                    IllegalStateException("No face detected in image ${index + 1}")
                )
            }
        }

        AppLogger.d("RegisterFaceUseCase: Validating and saving ${images.size} face images")
        return repository.registerFace(images)
    }
}