package com.naval.dopara.ui.home.widgets

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.dopara.util.common.Constants
import java.util.concurrent.TimeUnit

/**
 * Custom circular progress view for displaying the timer.
 * Shows an arc with color transitions and remaining time text.
 */
class CircularTimerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var totalTimeMillis: Long = 0L
    private var remainingTimeMillis: Long = 0L

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 12f * resources.displayMetrics.density
        color = 0xFFE0E0E0.toInt()
        strokeCap = Paint.Cap.ROUND
    }

    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 12f * resources.displayMetrics.density
        strokeCap = Paint.Cap.ROUND
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 48f * resources.displayMetrics.scaledDensity
        textAlign = Paint.Align.CENTER
        color = 0xFF202124.toInt()
    }

    fun setTime(total: Long, remaining: Long) {
        totalTimeMillis = total
        remainingTimeMillis = remaining
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val strokeWidth = bgPaint.strokeWidth
        val rect = RectF(
            strokeWidth / 2, strokeWidth / 2,
            width - strokeWidth / 2, height - strokeWidth / 2
        )

        // Background circle
        canvas.drawArc(rect, -90f, 360f, false, bgPaint)

        // Progress arc
        if (totalTimeMillis > 0) {
            val fraction = remainingTimeMillis.toFloat() / totalTimeMillis.toFloat()
            val sweepAngle = fraction * 360f

            // Color based on remaining fraction
            progressPaint.color = when {
                fraction > Constants.PERCENT_THRESHOLD_YELLOW -> Constants.TIMER_COLOR_GREEN
                fraction > Constants.PERCENT_THRESHOLD_RED -> Constants.TIMER_COLOR_YELLOW
                else -> Constants.TIMER_COLOR_RED
            }

            canvas.drawArc(rect, -90f, sweepAngle, false, progressPaint)
        }

        // Center text
        val timeText = formatTime(remainingTimeMillis)
        val yOffset = (textPaint.descent() + textPaint.ascent()) / 2
        canvas.drawText(timeText, width / 2f, height / 2f - yOffset, textPaint)
    }

    private fun formatTime(millis: Long): String {
        val hours = TimeUnit.MILLISECONDS.toHours(millis)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60
        return if (hours > 0) String.format("%d:%02d:%02d", hours, minutes, seconds)
        else String.format("%02d:%02d", minutes, seconds)
    }
}