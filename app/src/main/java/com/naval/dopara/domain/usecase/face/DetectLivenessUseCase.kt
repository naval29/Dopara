package com.naval.dopara.domain.usecase.face

import android.graphics.Bitmap
import com.dopara.ml.LivenessDetector
import com.dopara.ml.LivenessResult
import javax.inject.Inject

/**
 * Use case for detecting liveness (preventing photo spoofing).
 */
class DetectLivenessUseCase @Inject constructor(
    private val livenessDetector: LivenessDetector
) {

    /**
     * Checks if the face in the given image is a live person.
     *
     * @param bitmap The face image to check.
     * @return LivenessResult with success/failure and confidence.
     */
    suspend operator fun invoke(bitmap: Bitmap): LivenessResult {
        return livenessDetector.detectLiveness(bitmap)
    }
}