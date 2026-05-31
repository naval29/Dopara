package com.naval.dopara.ui.facesetup

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.graphics.Bitmap
import androidx.activity.viewModels
import androidx.camera.view.PreviewView
import com.dopara.R
import com.dopara.data.local.preferences.PreferencesManager
import com.dopara.ui.appselection.AppSelectionActivity
import com.dopara.ui.common.BaseActivity
import com.dopara.service.camera.CameraService
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import java.io.File

@AndroidEntryPoint
class FaceRegistrationActivity : BaseActivity<com.dopara.databinding.ActivityFaceRegistrationBinding>() {

    @Inject lateinit var preferencesManager: PreferencesManager
    @Inject lateinit var cameraService: CameraService
    private val viewModel: FaceSetupViewModel by viewModels()

    private val capturedImages = mutableListOf<Bitmap>()

    override fun getViewBinding() = com.dopara.databinding.ActivityFaceRegistrationBinding.inflate(layoutInflater)
    override fun getLayoutRes() = R.layout.activity_face_registration

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize camera preview
        cameraService.initializeCamera(
            lifecycleOwner = this,
            previewView = binding.cameraPreview,
            onError = { showToast(it) }
        )

        binding.btnCapture.setOnClickListener {
            captureFace()
        }

        binding.btnSkip.setOnClickListener {
            // Allow skipping face registration for testing
            preferencesManager.lastSetupStep = 3
            startActivity(Intent(this, AppSelectionActivity::class.java))
            finish()
        }

        observeViewModel()
    }

    private fun captureFace() {
        viewModel.capturePhoto(cameraService) { photoFile ->
            val bitmap = BitmapFactory.decodeFile(photoFile.absolutePath)
            if (bitmap != null) {
                capturedImages.add(bitmap)
                updateCaptureProgress()

                if (capturedImages.size >= 5) {
                    viewModel.registerFaces(capturedImages.toList())
                }
            }
        }
    }

    private fun updateCaptureProgress() {
        val count = capturedImages.size
        binding.tvProgress.text = "$count / 5 angles captured"
        binding.progressBar.progress = count * 20

        when (count) {
            1 -> binding.tvInstruction.text = "Now turn your head slightly left"
            2 -> binding.tvInstruction.text = "Now turn your head slightly right"
            3 -> binding.tvInstruction.text = "Now look slightly up"
            4 -> binding.tvInstruction.text = "Now look slightly down"
            5 -> binding.tvInstruction.text = "All angles captured!"
        }
    }

    private fun observeViewModel() {
        viewModel.registrationComplete.observe(this) { success ->
            if (success) {
                showToast("Face registered successfully!")
                preferencesManager.lastSetupStep = 3
                startActivity(Intent(this, AppSelectionActivity::class.java))
                finish()
            } else {
                capturedImages.clear()
                updateCaptureProgress()
                showToast("Registration failed. Please try again.")
            }
        }

        viewModel.error.observe(this) { errorMsg ->
            errorMsg?.let { showToast(it) }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraService.release()
    }
}