package com.naval.dopara.util.extensions

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import java.io.ByteArrayOutputStream

/**
 * Convenience extension functions for Android Bitmap.
 */

fun Bitmap.toByteArray(quality: Int = 85): ByteArray {
    val stream = ByteArrayOutputStream()
    compress(Bitmap.CompressFormat.JPEG, quality, stream)
    return stream.toByteArray()
}

fun ByteArray.toBitmap(): Bitmap? {
    return try {
        BitmapFactory.decodeByteArray(this, 0, size)
    } catch (e: Exception) {
        null
    }
}

fun Bitmap.resize(newWidth: Int, newHeight: Int): Bitmap {
    val scaleX = newWidth.toFloat() / width
    val scaleY = newHeight.toFloat() / height
    val matrix = Matrix().apply {
        postScale(scaleX, scaleY)
    }
    return Bitmap.createBitmap(this, 0, 0, width, height, matrix, true)
}

fun Bitmap.rotate(degrees: Float): Bitmap {
    val matrix = Matrix().apply {
        postRotate(degrees)
    }
    return Bitmap.createBitmap(this, 0, 0, width, height, matrix, true)
}