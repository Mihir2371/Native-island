package com.nativeisland.app

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent

class IslandAccessibilityService : AccessibilityService() {
    companion object {
        const val PREFS = "native_island_settings"
        const val ACTION_REFRESH = "com.nativeisland.app.REFRESH_ISLAND"
        const val ACTION_NOTIFICATION = "com.nativeisland.app.SHOW_NOTIFICATION"
        const val EXTRA_APP = "notification_app"
        const val EXTRA_TITLE = "notification_title"
        const val EXTRA_TEXT = "notification_text"
        const val KEY_SHAPE = "shape"
        const val KEY_WIDTH = "width"
        const val KEY_HEIGHT = "height"
        const val KEY_X = "offset_x"
        const val KEY_Y = "offset_y"
        const val KEY_AUTO_EXPAND = "auto_expand"
        const val KEY_COLLAPSE_TENTHS = "collapse_tenths"

        const val SHAPE_PILL = 1
        const val SHAPE_IPHONE = 2
    }

    private lateinit var windowManager: WindowManager
    private var islandView: IslandOverlayView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var receiverRegistered = false
    private val handler = Handler(Looper.getMainLooper())
    private val clearNotification = Runnable { islandView?.clearNotification(); updateIsland() }

    private val refreshReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == ACTION_NOTIFICATION) {
                val app = intent.getStringExtra(EXTRA_APP).orEmpty()
                val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
                val text = intent.getStringExtra(EXTRA_TEXT).orEmpty()
                val preferences = getSharedPreferences(PREFS, MODE_PRIVATE)
                if (preferences.getBoolean(KEY_AUTO_EXPAND, true)) {
                    islandView?.showNotification(app, title, text)
                    handler.removeCallbacks(clearNotification)
                    updateIsland()
                    val tenths = preferences.getInt(KEY_COLLAPSE_TENTHS, 45).coerceIn(10, 100)
                    handler.postDelayed(clearNotification, tenths * 100L)
                }
            } else {
                updateIsland()
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val filter = IntentFilter().apply { addAction(ACTION_REFRESH); addAction(ACTION_NOTIFICATION) }
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(refreshReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(refreshReceiver, filter)
        }
        receiverRegistered = true
        updateIsland()
    }

    private fun updateIsland() {
        val preferences = getSharedPreferences(PREFS, MODE_PRIVATE)
        val widthDp = if (islandView?.hasNotification == true) {
            minOf(340, (resources.displayMetrics.widthPixels / resources.displayMetrics.density).toInt() - 24).coerceAtLeast(220)
        } else preferences.getInt(KEY_WIDTH, 126).coerceIn(72, 300)
        val heightDp = if (islandView?.hasNotification == true) 104 else preferences.getInt(KEY_HEIGHT, 36).coerceIn(22, 100)
        val shape = preferences.getInt(KEY_SHAPE, SHAPE_PILL)
        val offsetX = preferences.getInt(KEY_X, 0)
        val offsetY = preferences.getInt(KEY_Y, 0)

        val view = islandView ?: IslandOverlayView(this).also { islandView = it }
        view.configure(shape)

        val params = layoutParams ?: WindowManager.LayoutParams(
            dp(widthDp),
            dp(heightDp),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).also { layoutParams = it }

        params.width = dp(widthDp)
        params.height = dp(heightDp)
        params.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        params.x = dp(offsetX)
        params.y = dp(offsetY)
        if (Build.VERSION.SDK_INT >= 28) {
            params.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }

        try {
            if (view.isAttachedToWindow) {
                windowManager.updateViewLayout(view, params)
            } else {
                windowManager.addView(view, params)
            }
        } catch (_: Exception) {
            // The service may be shutting down while settings are being changed.
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Events are intentionally not inspected. The service only hosts the overlay.
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        handler.removeCallbacks(clearNotification)
        if (receiverRegistered) {
            try {
                unregisterReceiver(refreshReceiver)
            } catch (_: Exception) {
            }
            receiverRegistered = false
        }
        islandView?.let {
            try {
                if (it.isAttachedToWindow) windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }
        islandView = null
        super.onDestroy()
    }
}
