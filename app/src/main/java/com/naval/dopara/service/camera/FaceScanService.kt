package com.naval.dopara.service.camera

import android.graphics.Bitmap
import com.dopara.data.model.FaceScanResult
import com.dopara.data.repository.FaceRecognitionRepository
import com.dopara.util.camera.CameraHelper
import com.dopara.util.common.AppLogger
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Service for performing face scans with or without a camera preview.
 */
@Singleton
class FaceScanService @Inject constructor(
    private val faceRecognitionRepository: FaceRecognitionRepository,
    private val cameraHelper: CameraHelper
) {

    /**
     * Performs a face scan using the front camera and verifies against stored data.
     *
     * @return FaceScanResult indicating verification status.
     */
    suspend fun scanFace(): FaceScanResult {
        return try {
            val bitmap = cameraHelper.captureFrontCameraImage()
            if (bitmap == null) {
                return FaceScanResult.FaceNotDetected
            }

            val result = faceRecognitionRepository.verifyFace(bitmap)
            AppLogger.d("Face scan result: $result")
            result
        } catch (e: Exception) {
            AppLogger.e("Face scan error", e)
            FaceScanResult.FaceNotDetected
        }
    }

    /**
     * Performs a face scan optimized for background (no preview, lower resolution).
     *
     * @return FaceScanResult indicating verification status.
     */
    suspend fun scanFaceInBackground(): FaceScanResult {
        return try {
            val bitmap = cameraHelper.captureBackgroundImage()
            if (bitmap == null) {
                return FaceScanResult.FaceNotDetected
            }

            val result = faceRecognitionRepository.verifyFace(bitmap)
            AppLogger.d("Background face scan result: $result")
            result
        } catch (e: Exception) {
            AppLogger.e("Background face scan error", e)
            FaceScanResult.FaceNotDetected
        }
    }
}