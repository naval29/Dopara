package com.naval.dopara.ui.facesetup

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dopara.domain.usecase.face.RegisterFaceUseCase
import android.graphics.Bitmap
import com.dopara.service.camera.CameraService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class FaceSetupViewModel @Inject constructor(
    private val registerFaceUseCase: RegisterFaceUseCase
) : ViewModel() {

    private val _registrationComplete = MutableLiveData<Boolean>()
    val registrationComplete: LiveData<Boolean> = _registrationComplete

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun capturePhoto(cameraService: CameraService, onPhotoCaptured: (File) -> Unit) {
        viewModelScope.launch {
            try {
                val photoFile = cameraService.capturePhoto()
                onPhotoCaptured(photoFile)
            } catch (e: Exception) {
                _error.value = "Failed to capture photo: ${e.message}"
            }
        }
    }

    fun registerFaces(images: List<Bitmap>) {
        viewModelScope.launch {
            val result = registerFaceUseCase(images)
            result.fold(
                onSuccess = {
                    _registrationComplete.value = true
                },
                onFailure = { e ->
                    _error.value = e.message ?: "Registration failed"
                    _registrationComplete.value = false
                }
            )
        }
    }
}