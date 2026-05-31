package com.naval.dopara.ui.facesetup

import android.content.Context
import android.util.AttributeSet
import androidx.camera.view.PreviewView

/**
 * Custom CameraX preview view for face registration.
 */
class CameraPreviewView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PreviewView(context, attrs, defStyleAttr) {
    // Uses CameraX PreviewView as the base.
    // Custom behavior can be added here if needed.
}