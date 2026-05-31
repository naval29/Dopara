package com.naval.dopara.domain.usecase.face

import android.graphics.Bitmap
import com.dopara.data.model.FaceScanResult
import com.dopara.data.repository.FaceRecognitionRepository
import javax.inject.Inject

/**
 * Use case for verifying a face against stored embeddings.
 */
class VerifyFaceUseCase @Inject constructor(
    private val repository: FaceRecognitionRepository
) {

    /**
     * Verifies a face image against stored embeddings.
     *
     * @param bitmap The captured face image.
     * @return FaceScanResult indicating verification status.
     */
    suspend operator fun invoke(bitmap: Bitmap): FaceScanResult {
        return repository.verifyFace(bitmap)
    }
}