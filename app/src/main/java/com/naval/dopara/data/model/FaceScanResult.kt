package com.naval.dopara.data.model

/**
 * Sealed class representing the result of a face scan operation.
 */
sealed class FaceScanResult {
    /**
     * Face was verified successfully against stored embeddings.
     */
    data class Verified(val confidenceScore: Float = 0.0f) : FaceScanResult()

    /**
     * Face was detected but did not match stored embeddings.
     */
    data class NotVerified(val confidenceScore: Float = 0.0f) : FaceScanResult()

    /**
     * No face data has been stored yet (first-time user).
     */
    data object NoDataStored : FaceScanResult()

    /**
     * No face was detected in the captured image.
     */
    data object FaceNotDetected : FaceScanResult()

    /**
     * Returns true if the face was successfully verified.
     */
    fun isVerified(): Boolean = this is Verified
}