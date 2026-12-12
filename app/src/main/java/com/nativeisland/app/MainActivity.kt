package com.nativeisland.app

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Switch

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences(IslandAccessibilityService.PREFS, MODE_PRIVATE) }
    private lateinit var content: LinearLayout
    private lateinit var nav: LinearLayout
    private var currentTab = 0

    private val bg = Color.rgb(16, 17, 21)
    private val surface = Color.rgb(31, 32, 37)
    private val border = Color.rgb(64, 65, 72)
    private val primary = Color.rgb(185, 194, 255)
    private val muted = Color.rgb(174, 176, 187)
    private val white = Color.rgb(245, 245, 249)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }

        val shell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(18))
        }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            addView(content)
        }
        shell.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(8), dp(8), dp(8))
            background = rounded(Color.rgb(38, 39, 45), dp(28), border, dp(1))
        }
        val navHolder = LinearLayout(this).apply {
            setPadding(dp(14), dp(0), dp(14), dp(12))
            addView(nav, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(72)
            ))
        }
        shell.addView(navHolder)
        setContentView(shell)
        render()
    }

    private fun render() {
        content.removeAllViews()
        nav.removeAllViews()
        when (currentTab) {
            0 -> homePage()
            1 -> featuresPage()
            2 -> appearancePage()
            else -> aboutPage()
        }
        val labels = listOf("Home", "Features", "Appearance", "About")
        val symbols = listOf("⌂", "▦", "◉", "ⓘ")
        labels.forEachIndexed { index, label ->
            val selected = currentTab == index
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(2), dp(4), dp(2))
                isClickable = true
                isFocusable = true
                setOnClickListener { currentTab = index; render() }
            }
            val icon = TextView(this).apply {
                text = symbols[index]
                textSize = 22f
                gravity = Gravity.CENTER
                setTextColor(if (selected) Color.rgb(22, 37, 75) else muted)
                if (selected) background = rounded(primary, dp(24))
                setPadding(dp(18), dp(2), dp(18), dp(2))
            }
            item.addView(icon)
            item.addView(TextView(this).apply {
                text = label
                textSize = 11f
                setTextColor(if (selected) white else muted)
                setTypeface(typeface, if (selected) Typeface.BOLD else Typeface.NORMAL)
                gravity = Gravity.CENTER
                setPadding(0, dp(3), 0, 0)
            })
            nav.addView(item, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
        }
    }

    private fun homePage() {
        heading("Native Island", "Your floating island, your style.")
        sectionTitle("Quick setup")
        val hero = card()
        hero.addView(TextView(this).apply {
            text = "◉"
            textSize = 28f
            setTextColor(primary)
            gravity = Gravity.CENTER
            background = rounded(Color.rgb(48, 53, 76), dp(18))
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }, LinearLayout.LayoutParams(dp(56), dp(56)))
        hero.addView(space(12))
        hero.addView(label("Island overlay", 19f, white, true))
        hero.addView(label("Enable the accessibility service to display the island over other apps.", 14f, muted))
        hero.addView(space(14))
        hero.addView(actionButton("Open accessibility settings") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        hero.addView(space(8))
        hero.addView(actionButton("Enable notification access") {
            startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
        })
        hero.addView(space(8))
        hero.addView(actionButton("Enable notification access") {
            startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
        })
        content.addView(hero)
        sectionTitle("At a glance")
        val status = card()
        infoRow(status, "▣", "Current style", if (prefs.getInt(IslandAccessibilityService.KEY_SHAPE, 1) == 2) "iPhone 13-style notch" else "Dynamic Island pill", 0xFFB58BEA.toInt())
        divider(status)
        infoRow(status, "↔", "Island size", "${prefs.getInt(IslandAccessibilityService.KEY_WIDTH, 126)} × ${prefs.getInt(IslandAccessibilityService.KEY_HEIGHT, 36)} dp", 0xFF55C6C2.toInt())
        content.addView(status)
        sectionTitle("Make it yours")
        addFeatureCard("Appearance", "Choose a shape, adjust width and height.", "◈", 0xFFB58BEA.toInt()) { currentTab = 2; render() }
        addFeatureCard("Position", "Fine-tune horizontal and vertical placement.", "↕", 0xFF55C6C2.toInt()) { currentTab = 2; render() }
    }

    private fun featuresPage() {
        heading("Features", "The tools that shape your island.")
        sectionTitle("What you can customize")
        val group = card()
        infoRow(group, "▦", "Island styles", "Dynamic Island pill and iPhone 13-style notch", 0xFFB58BEA.toInt())
        divider(group)
        infoRow(group, "↔", "Size controls", "Adjust the width and height in dp", 0xFF3997F5.toInt())
        divider(group)
        infoRow(group, "⌖", "Position controls", "Move the overlay horizontally and vertically", 0xFFF0A83B.toInt())
        divider(group)
        infoRow(group, "♧", "Accessibility overlay", "Draws above apps without reading screen content", 0xFF55C6C2.toInt())
        content.addView(group)
        sectionTitle("Notifications")
        val notifications = card()
        notifications.addView(label("Notification previews", 16f, white, true))
        notifications.addView(space(5))
        notifications.addView(label("Show incoming app notifications briefly in an expanded island card. Notification access is optional and can be revoked in Android settings.", 14f, muted))
        notifications.addView(space(12))
        notifications.addView(actionButton("Manage notification access") {
            startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
        })
        content.addView(notifications)
        sectionTitle("Coming later")
        val note = card()
        note.addView(label("Media controls, calls, timers, navigation, gestures and dynamic activity cards are not implemented yet.", 14f, muted))
        content.addView(note)
    }

    private fun appearancePage() {
        heading("Appearance", "Tune the island to fit your screen.")
        sectionTitle("Island style")
        val styleCard = card()
        val styles = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
        val selectedShape = prefs.getInt(IslandAccessibilityService.KEY_SHAPE, IslandAccessibilityService.SHAPE_PILL)
            .takeIf { it == IslandAccessibilityService.SHAPE_PILL || it == IslandAccessibilityService.SHAPE_IPHONE }
            ?: IslandAccessibilityService.SHAPE_PILL
        listOf(
            "Dynamic Island pill" to IslandAccessibilityService.SHAPE_PILL,
            "iPhone 13-style notch" to IslandAccessibilityService.SHAPE_IPHONE
        ).forEach { (title, value) ->
            styles.addView(RadioButton(this).apply {
                id = value
                text = title
                textSize = 15f
                setTextColor(white)
                buttonTintList = ColorStateList.valueOf(primary)
                isChecked = selectedShape == value
                setPadding(dp(4), dp(8), 0, dp(8))
            })
        }
        styles.setOnCheckedChangeListener { _, checked ->
            if (checked == IslandAccessibilityService.SHAPE_PILL || checked == IslandAccessibilityService.SHAPE_IPHONE) {
                prefs.edit().putInt(IslandAccessibilityService.KEY_SHAPE, checked).apply()
                refreshOverlay()
            }
        }
        styleCard.addView(styles)
        content.addView(styleCard)

        sectionTitle("Size")
        val sizeCard = card()
        addSetting(sizeCard, "Width", IslandAccessibilityService.KEY_WIDTH, 72, 300, 126)
        divider(sizeCard)
        addSetting(sizeCard, "Height", IslandAccessibilityService.KEY_HEIGHT, 22, 100, 36)
        content.addView(sizeCard)

        sectionTitle("Position")
        val positionCard = card()
        addSetting(positionCard, "Horizontal offset", IslandAccessibilityService.KEY_X, -200, 200, 0)
        divider(positionCard)
        addSetting(positionCard, "Vertical offset from top", IslandAccessibilityService.KEY_Y, 0, 180, 0)
        content.addView(positionCard)
        sectionTitle("Behavior")
        val behaviorCard = card()
        val autoExpand = Switch(this).apply {
            text = "Auto-expand for notifications"
            textSize = 15f
            setTextColor(white)
            isChecked = prefs.getBoolean(IslandAccessibilityService.KEY_AUTO_EXPAND, true)
            setOnCheckedChangeListener { _, checked -> prefs.edit().putBoolean(IslandAccessibilityService.KEY_AUTO_EXPAND, checked).apply() }
        }
        behaviorCard.addView(autoExpand)
        behaviorCard.addView(space(8))
        behaviorCard.addView(label("Automatically expand the island when a supported notification popup arrives.", 13f, muted))
        behaviorCard.addView(space(14))
        val timerLabel = label("", 14f, white, true)
        behaviorCard.addView(timerLabel)
        val timerSeek = SeekBar(this).apply {
            max = 18
            progress = (prefs.getInt(IslandAccessibilityService.KEY_COLLAPSE_TENTHS, 45).coerceIn(10, 100) - 10) / 5
            progressTintList = ColorStateList.valueOf(primary)
            thumbTintList = ColorStateList.valueOf(primary)
        }
        fun updateTimer(progress: Int) {
            val tenths = 10 + progress * 5
            timerLabel.text = "Auto-collapse delay: " + (tenths / 10) + "." + (tenths % 10) + " s"
            prefs.edit().putInt(IslandAccessibilityService.KEY_COLLAPSE_TENTHS, tenths).apply()
        }
        updateTimer(timerSeek.progress)
        timerSeek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) { if (fromUser) updateTimer(progress) }
            override fun onStartTrackingTouch(bar: SeekBar?) = Unit
            override fun onStopTrackingTouch(bar: SeekBar?) = Unit
        })
        behaviorCard.addView(timerSeek, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44)))
        behaviorCard.addView(label("Choose from 1 to 10 seconds in 0.5-second steps.", 12f, muted))
        content.addView(behaviorCard)
        content.addView(space(10))
        content.addView(label("Changes are saved automatically and applied to the overlay.", 13f, muted))
    }

    private fun aboutPage() {
        heading("About", "A small, native Android island.")
        val about = card()
        about.addView(label("Native Island", 20f, white, true))
        about.addView(space(6))
        about.addView(label("Built with Kotlin, Android Views and custom Canvas drawing. No Jetpack Compose, root access or Shizuku required.", 14f, muted))
        content.addView(about)
        sectionTitle("Privacy")
        val privacy = card()
        privacy.addView(label("The accessibility service hosts the floating overlay. It does not retrieve window content, inspect screen text or perform gestures.", 14f, muted))
        content.addView(privacy)
        sectionTitle("Version")
        val version = card()
        infoRow(version, "ⓘ", "App version", "0.1.0 · Early foundation", 0xFFB58BEA.toInt())
        content.addView(version)
    }

    private fun heading(title: String, subtitle: String) {
        content.addView(label(title, 31f, white, true))
        content.addView(space(4))
        content.addView(label(subtitle, 14f, muted))
        content.addView(space(24))
    }

    private fun sectionTitle(title: String) {
        content.addView(label(title, 18f, white, true))
        content.addView(space(10))
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(14), dp(16), dp(14))
        background = rounded(surface, dp(24), border, dp(1))
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            bottomMargin = dp(22)
        }
    }

    private fun infoRow(parent: LinearLayout, symbol: String, title: String, detail: String, accent: Int) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, dp(8))
        }
        val icon = TextView(this).apply {
            text = symbol
            textSize = 21f
            gravity = Gravity.CENTER
            setTextColor(accent)
            background = rounded(Color.argb(38, Color.red(accent), Color.green(accent), Color.blue(accent)), dp(15))
        }
        row.addView(icon, LinearLayout.LayoutParams(dp(48), dp(48)))
        row.addView(space(12))
        val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        texts.addView(label(title, 16f, white, true))
        texts.addView(space(3))
        texts.addView(label(detail, 13f, muted))
        row.addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(label("›", 26f, muted))
        parent.addView(row)
    }

    private fun addFeatureCard(title: String, detail: String, symbol: String, accent: Int, click: () -> Unit) {
        val item = card().apply {
            isClickable = true
            isFocusable = true
            setOnClickListener { click() }
        }
        infoRow(item, symbol, title, detail, accent)
        content.addView(item)
    }

    private fun addSetting(parent: LinearLayout, title: String, key: String, min: Int, max: Int, default: Int) {
        val labelView = label("", 14f, white, true)
        parent.addView(labelView)
        val seek = SeekBar(this).apply {
            this.max = max - min
            progress = prefs.getInt(key, default).coerceIn(min, max) - min
            progressTintList = ColorStateList.valueOf(primary)
            thumbTintList = ColorStateList.valueOf(primary)
        }
        fun update(value: Int) {
            labelView.text = "$title  ·  $value dp"
            prefs.edit().putInt(key, value).apply()
            refreshOverlay()
        }
        update(seek.progress + min)
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) update(progress + min)
            }
            override fun onStartTrackingTouch(bar: SeekBar?) = Unit
            override fun onStopTrackingTouch(bar: SeekBar?) = Unit
        })
        parent.addView(seek, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44)))
    }

    private fun actionButton(title: String, click: () -> Unit) = Button(this).apply {
        text = title
        isAllCaps = false
        textSize = 14f
        setTextColor(Color.rgb(25, 34, 62))
        background = rounded(primary, dp(18))
        setOnClickListener { click() }
    }

    private fun divider(parent: LinearLayout) {
        parent.addView(View(this).apply { setBackgroundColor(border) }, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(1)
        ).apply { topMargin = dp(5); bottomMargin = dp(5) })
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setLineSpacing(dp(2).toFloat(), 1f)
        }

    private fun space(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun rounded(color: Int, radius: Int, strokeColor: Int? = null, strokeWidth: Int = 0) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
            if (strokeColor != null && strokeWidth > 0) setStroke(strokeWidth, strokeColor)
        }

    private fun refreshOverlay() {
        sendBroadcast(Intent(IslandAccessibilityService.ACTION_REFRESH).setPackage(packageName))
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
