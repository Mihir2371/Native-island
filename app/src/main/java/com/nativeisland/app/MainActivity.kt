package com.nativeisland.app

import android.app.Activity
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Bundle
import android.view.View

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12, 12, 14)
        window.navigationBarColor = Color.rgb(12, 12, 14)
        setContentView(NativeIslandHomeView(this))
    }
}

/**
 * Lightweight UI foundation drawn directly with Android Canvas.
 * Keeping this as a single custom View avoids a declarative UI runtime.
 */
private class NativeIslandHomeView(
    context: android.content.Context
) : View(context) {
    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize =  thirtySp()
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        textAlign = Paint.Align.CENTER
    }

    private val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(174, 174, 182)
        textSize = twentySp()
        typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        textAlign = Paint.Align.CENTER
    }

    private val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(35, 35, 40)
        style = Paint.Style.FILL
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.rgb(12, 12, 14))

        val centerX = width / 2f
        val centerY = height / 2f

        canvas.drawRoundRect(
            centerX - 46f,
            centerY - 78f,
            centerX + 46f,
            centerY - 70f,
            4f,
            4f,
            accentPaint
        )

        canvas.drawText("Native Island", centerX, centerY - 18f, titlePaint)
        canvas.drawText(
            "Native Android UI foundation",
            centerX,
            centerY + 22f,
            subtitlePaint
        )
        canvas.drawText(
            "Island features are coming next.",
            centerX,
            centerY + 52f,
            subtitlePaint
        )
    }

    private fun thirtySp(): Float = 30f * resources.displayMetrics.scaledDensity
    private fun twentySp(): Float = 14f * resources.displayMetrics.scaledDensity
}
