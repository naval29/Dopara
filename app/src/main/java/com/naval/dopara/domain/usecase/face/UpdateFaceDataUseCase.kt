package com.naval.dopara.domain.usecase.face

import android.graphics.Bitmap
import com.dopara.data.repository.FaceRecognitionRepository
import javax.inject.Inject

/**
 * Use case for re-registering face data with new embeddings.
 */
class UpdateFaceDataUseCase @Inject constructor(
    private val repository: FaceRecognitionRepository
) {

    /**
     * Updates stored face data with new images.
     *
     * @param images List of 5 new face images.
     * @return Result indicating success or failure.
     */
    suspend operator fun invoke(images: List<Bitmap>): Result<Unit> {
        return repository.registerFace(images)
    }
}