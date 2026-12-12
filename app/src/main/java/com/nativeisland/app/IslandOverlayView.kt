package com.nativeisland.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.View

class IslandOverlayView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        style = Paint.Style.FILL
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = dp(14).toFloat()
    }
    private val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFB9BAC4.toInt()
        textSize = dp(12).toFloat()
    }
    private var shape = IslandAccessibilityService.SHAPE_PILL
    private var appName = ""
    private var notificationTitle = ""
    private var notificationText = ""
    val hasNotification: Boolean get() = notificationTitle.isNotBlank() || notificationText.isNotBlank()

    fun configure(newShape: Int) {
        shape = if (newShape == IslandAccessibilityService.SHAPE_IPHONE) IslandAccessibilityService.SHAPE_IPHONE
        else IslandAccessibilityService.SHAPE_PILL
        invalidate()
    }

    fun showNotification(app: String, title: String, text: String) {
        appName = app.take(40)
        notificationTitle = title.take(90)
        notificationText = text.take(150)
        invalidate()
    }

    fun clearNotification() {
        appName = ""
        notificationTitle = ""
        notificationText = ""
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        if (hasNotification) {
            drawNotification(canvas, w, h)
        } else {
            when (shape) {
                IslandAccessibilityService.SHAPE_IPHONE -> drawIPhoneNotch(canvas, w, h)
                else -> canvas.drawRoundRect(0f, 0f, w, h, h / 2f, h / 2f, paint)
            }
        }
    }

    private fun drawNotification(canvas: Canvas, w: Float, h: Float) {
        paint.color = 0xFF202127.toInt()
        canvas.drawRoundRect(0f, 0f, w, h, dp(26).toFloat(), dp(26).toFloat(), paint)
        paint.color = 0xFF484A54.toInt()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(1).toFloat()
        canvas.drawRoundRect(dp(0.5f), dp(0.5f), w - dp(0.5f), h - dp(0.5f),
            dp(26).toFloat(), dp(26).toFloat(), paint)
        paint.style = Paint.Style.FILL
        val left = dp(18).toFloat()
        canvas.drawText(appName.ifBlank { "Notification" }, left, dp(27).toFloat(), mutedPaint)
        val title = fit(notificationTitle.ifBlank { notificationText }, w - dp(36), textPaint)
        canvas.drawText(title, left, dp(53).toFloat(), textPaint)
        if (notificationTitle.isNotBlank() && notificationText.isNotBlank()) {
            val detail = fit(notificationText, w - dp(36), mutedPaint)
            canvas.drawText(detail, left, dp(77).toFloat(), mutedPaint)
        }
    }

    private fun fit(value: String, maxWidth: Float, p: Paint): String {
        var result = value.replace('\n', ' ')
        while (result.isNotEmpty() && p.measureText(result) > maxWidth) {
            result = result.dropLast(1)
        }
        return if (result.length < value.length) result.dropLast(1) + "…" else result
    }

    private fun drawIPhoneNotch(canvas: Canvas, w: Float, h: Float) {
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, h * 0.62f)
            cubicTo(w, h * 0.84f, w * 0.88f, h, w * 0.72f, h)
            lineTo(w * 0.28f, h)
            cubicTo(w * 0.12f, h, 0f, h * 0.84f, 0f, h * 0.62f)
            close()
        }
        paint.color = Color.BLACK
        canvas.drawPath(path, paint)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
    private fun dp(value: Float): Int = (value * resources.displayMetrics.density).toInt()
}
