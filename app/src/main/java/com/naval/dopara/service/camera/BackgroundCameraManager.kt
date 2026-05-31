package com.naval.dopara.service.camera

import android.graphics.Bitmap
import com.dopara.util.camera.CameraHelper
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages background camera operations without a preview surface.
 */
@Singleton
class BackgroundCameraManager @Inject constructor(
    private val cameraHelper: CameraHelper
) {

    /**
     * Captures a single image from the front camera for background face scanning.
     *
     * @return Bitmap of the captured image or null on failure.
     */
    suspend fun captureImage(): Bitmap? {
        return cameraHelper.captureBackgroundImage()
    }
}