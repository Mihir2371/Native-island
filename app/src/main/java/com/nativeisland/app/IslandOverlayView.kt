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
    private var shape = IslandAccessibilityService.SHAPE_PILL

    fun configure(newShape: Int) {
        shape = newShape
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        when (shape) {
            IslandAccessibilityService.SHAPE_IPHONE -> drawIPhoneNotch(canvas, w, h)
            IslandAccessibilityService.SHAPE_WATERDROP -> drawWaterdrop(canvas, w, h)
            else -> canvas.drawRoundRect(0f, 0f, w, h, h / 2f, h / 2f, paint)
        }
    }

    private fun drawIPhoneNotch(canvas: Canvas, w: Float, h: Float) {
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, h * 0.48f)
            cubicTo(w, h * 0.78f, w * 0.88f, h, w * 0.72f, h)
            lineTo(w * 0.28f, h)
            cubicTo(w * 0.12f, h, 0f, h * 0.78f, 0f, h * 0.48f)
            close()
        }
        canvas.drawPath(path, paint)
    }

    private fun drawWaterdrop(canvas: Canvas, w: Float, h: Float) {
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            cubicTo(w, h * 0.50f, w * 0.78f, h * 0.72f, w * 0.58f, h * 0.90f)
            cubicTo(w * 0.53f, h * 0.96f, w * 0.47f, h, w * 0.42f, h * 0.90f)
            cubicTo(w * 0.22f, h * 0.72f, 0f, h * 0.50f, 0f, 0f)
            close()
        }
        canvas.drawPath(path, paint)
    }
}
