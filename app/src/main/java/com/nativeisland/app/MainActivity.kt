package com.nativeisland.app

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.TextView

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences(IslandAccessibilityService.PREFS, MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12, 12, 14)
        window.navigationBarColor = Color.rgb(12, 12, 14)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(24), dp(22), dp(28))
            setBackgroundColor(Color.rgb(12, 12, 14))
        }
        setContentView(root)

        root.addView(text("Native Island", 28f, Color.WHITE, true))
        root.addView(text("Customize the floating cutout overlay.", 14f, 0xFFB0B0B8.toInt()))
        root.addView(spacer(18))

        root.addView(text("Island style", 17f, Color.WHITE, true))
        val styles = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
        val selectedShape = prefs.getInt(
            IslandAccessibilityService.KEY_SHAPE,
            IslandAccessibilityService.SHAPE_PILL
        ).takeIf {
            it == IslandAccessibilityService.SHAPE_PILL ||
                it == IslandAccessibilityService.SHAPE_IPHONE
        } ?: IslandAccessibilityService.SHAPE_PILL
        val styleOptions = listOf(
            "Dynamic Island pill" to IslandAccessibilityService.SHAPE_PILL,
            "iPhone 13-style notch" to IslandAccessibilityService.SHAPE_IPHONE
        )
        styleOptions.forEach { (label, value) ->
            val radio = RadioButton(this).apply {
                id = value
                text = label
                textSize = 15f
                setTextColor(Color.WHITE)
                buttonTintList = android.content.res.ColorStateList.valueOf(0xFFB8B8C0.toInt())
                isChecked = selectedShape == value
            }
            styles.addView(radio)
        }
        styles.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == IslandAccessibilityService.SHAPE_PILL ||
                checkedId == IslandAccessibilityService.SHAPE_IPHONE
            ) {
                prefs.edit().putInt(IslandAccessibilityService.KEY_SHAPE, checkedId).apply()
                refreshOverlay()
            }
        }
        root.addView(styles)
        root.addView(spacer(12))

        root.addView(text("Size", 17f, Color.WHITE, true))
        addSetting(root, "Width", IslandAccessibilityService.KEY_WIDTH, 72, 300, 126, "dp")
        addSetting(root, "Height", IslandAccessibilityService.KEY_HEIGHT, 22, 100, 36, "dp")

        root.addView(spacer(12))
        root.addView(text("Position", 17f, Color.WHITE, true))
        addSetting(root, "Horizontal offset", IslandAccessibilityService.KEY_X, -200, 200, 0, "dp")
        addSetting(root, "Vertical offset from top", IslandAccessibilityService.KEY_Y, 0, 180, 0, "dp")

        root.addView(spacer(18))
        root.addView(text(
            "To show the island over other apps, enable Native Island in Android Accessibility settings. The service does not read screen text or perform gestures.",
            13f,
            0xFFB0B0B8.toInt()
        ))
        root.addView(spacer(10))
        root.addView(Button(this).apply {
            text = "Enable / manage accessibility service"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
    }

    private fun addSetting(
        parent: LinearLayout,
        label: String,
        key: String,
        min: Int,
        max: Int,
        default: Int,
        unit: String
    ) {
        val labelView = text("", 14f, 0xFFE5E5EA.toInt())
        parent.addView(labelView)
        val seek = SeekBar(this).apply {
            this.max = max - min
            progress = (prefs.getInt(key, default).coerceIn(min, max) - min)
        }
        fun update(value: Int) {
            labelView.text = "$label: $value $unit"
            prefs.edit().putInt(key, value).apply()
            refreshOverlay()
        }
        update(seek.progress + min)
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                update(progress + min)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })
        parent.addView(seek, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
    }

    private fun refreshOverlay() {
        sendBroadcast(Intent(IslandAccessibilityService.ACTION_REFRESH).setPackage(packageName))
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        }

    private fun spacer(height: Int) = android.view.View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
