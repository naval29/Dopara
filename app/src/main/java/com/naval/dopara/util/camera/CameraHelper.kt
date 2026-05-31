package com.naval.dopara.util.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CaptureRequest
import android.media.Image
import android.media.ImageReader
import android.os.Handler
import android.os.HandlerThread
import android.util.Size
import android.view.Surface
import com.dopara.util.common.AppLogger
import com.dopara.util.common.Constants
import kotlinx.coroutines.suspendCancellableCoroutine
import java.nio.ByteBuffer
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Camera2 API helper for capturing images without a preview surface.
 * Used for background face scanning.
 */
class CameraHelper(private val context: Context) {

    private val cameraManager: CameraManager =
        context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

    private var backgroundThread: HandlerThread? = null
    private var backgroundHandler: Handler? = null

    /**
     * Starts a background thread for camera operations.
     */
    private fun startBackgroundThread() {
        backgroundThread = HandlerThread("CameraBackground").apply {
            start()
        }
        backgroundHandler = Handler(backgroundThread!!.looper)
    }

    /**
     * Stops the background thread.
     */
    private fun stopBackgroundThread() {
        backgroundThread?.quitSafely()
        backgroundThread = null
        backgroundHandler = null
    }

    /**
     * Finds the front-facing camera ID.
     */
    private fun getFrontCameraId(): String? {
        return cameraManager.cameraIdList.firstOrNull { cameraId ->
            val characteristics = cameraManager.getCameraCharacteristics(cameraId)
            val facing = characteristics.get(CameraCharacteristics.LENS_FACING)
            facing == CameraCharacteristics.LENS_FACING_FRONT
        }
    }

    /**
     * Captures a single frame from the front camera in the background.
     * Uses Camera2 API without a preview surface.
     */
    suspend fun captureFrontCameraImage(): Bitmap? = suspendCancellableCoroutine { continuation ->
        try {
            val frontCameraId = getFrontCameraId()
            if (frontCameraId == null) {
                AppLogger.w("No front camera found")
                continuation.resume(null)
                return@suspendCancellableCoroutine
            }

            startBackgroundThread()

            val handler = backgroundHandler ?: run {
                continuation.resume(null)
                return@suspendCancellableCoroutine
            }

            val imageReader = ImageReader.newInstance(
                Constants.CAMERA_BACKGROUND_WIDTH,
                Constants.CAMERA_BACKGROUND_HEIGHT,
                android.graphics.ImageFormat.JPEG,
                1
            )

            var cameraDevice: CameraDevice? = null
            var didResume = false

            imageReader.setOnImageAvailableListener({ reader ->
                if (didResume) return@setOnImageAvailableListener
                didResume = true

                val image: Image? = reader.acquireLatestImage()
                try {
                    val bitmap = image?.toBitmap()
                    continuation.resume(bitmap)
                } catch (e: Exception) {
                    continuation.resume(null)
                } finally {
                    image?.close()
                    imageReader.close()
                    cameraDevice?.close()
                    stopBackgroundThread()
                }
            }, handler)

            cameraManager.openCamera(frontCameraId, object : CameraDevice.StateCallback() {
                override fun onOpened(camera: CameraDevice) {
                    cameraDevice = camera
                    try {
                        val captureRequest = camera.createCaptureRequest(
                            CameraDevice.TEMPLATE_STILL_CAPTURE
                        ).apply {
                            addTarget(imageReader.surface)
                            set(CaptureRequest.CONTROL_MODE, CaptureRequest.CONTROL_MODE_AUTO)
                        }

                        camera.createCaptureSession(
                            listOf(imageReader.surface),
                            object : CameraCaptureSession.StateCallback() {
                                override fun onConfigured(session: CameraCaptureSession) {
                                    session.capture(captureRequest.build(), null, handler)
                                }

                                override fun onConfigureFailed(session: CameraCaptureSession) {
                                    if (!didResume) {
                                        didResume = true
                                        continuation.resume(null)
                                        imageReader.close()
                                        camera.close()
                                        stopBackgroundThread()
                                    }
                                }
                            },
                            handler
                        )
                    } catch (e: Exception) {
                        if (!didResume) {
                            didResume = true
                            continuation.resume(null)
                            imageReader.close()
                            camera.close()
                            stopBackgroundThread()
                        }
                    }
                }

                override fun onDisconnected(camera: CameraDevice) {
                    if (!didResume) {
                        didResume = true
                        continuation.resume(null)
                        imageReader.close()
                        camera.close()
                        stopBackgroundThread()
                    }
                }

                override fun onError(camera: CameraDevice, error: Int) {
                    if (!didResume) {
                        didResume = true
                        continuation.resume(null)
                        imageReader.close()
                        camera.close()
                        stopBackgroundThread()
                    }
                }
            }, handler)
        } catch (e: Exception) {
            AppLogger.e("Camera capture error", e)
            continuation.resume(null)
            stopBackgroundThread()
        }
    }

    /**
     * Captures an image optimized for background scanning (lower resolution).
     * Same as captureFrontCameraImage but configures for background usage.
     */
    suspend fun captureBackgroundImage(): Bitmap? {
        return captureFrontCameraImage()
    }

    /**
     * Converts a Camera2 Image to a Bitmap.
     */
    private fun Image.toBitmap(): Bitmap? {
        val buffer: ByteBuffer = planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        return try {
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (e: Exception) {
            AppLogger.e("Failed to decode image bytes", e)
            null
        }
    }
}