package com.naval.dopara.ui.facesetup

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

/**
 * Custom view that draws a face guide overlay with an oval shape
 * and status text for face registration.
 */
class FaceOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(180, 0, 0, 0)
        style = Paint.Style.FILL
    }

    private val ovalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.TRANSPARENT
        style = Paint.Style.FILL
        xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.CLEAR)
    }

    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 4f
        alpha = 180
    }

    private val successStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(255, 76, 175, 80)
        style = Paint.Style.STROKE
        strokeWidth = 6f
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 36f
        textAlign = Paint.Align.CENTER
    }

    var isSuccess = false
        set(value) {
            field = value
            invalidate()
        }

    var statusText: String = "Position your face in the frame"
        set(value) {
            field = value
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val ovalRect = RectF(
            width / 2f - 125f * resources.displayMetrics.density,
            height / 2f - 150f * resources.displayMetrics.density,
            width / 2f + 125f * resources.displayMetrics.density,
            height / 2f + 150f * resources.displayMetrics.density
        )

        // Draw dark background with transparent oval
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
        canvas.drawOval(ovalRect, ovalPaint)

        // Draw oval stroke
        val paint = if (isSuccess) successStrokePaint else strokePaint
        canvas.drawOval(ovalRect, paint)

        // Draw status text
        canvas.drawText(
            statusText,
            width / 2f,
            ovalRect.bottom + 60f * resources.displayMetrics.density,
            textPaint
        )
    }
}