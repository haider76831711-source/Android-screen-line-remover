package com.haidertech.displaylineremover

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.FrameLayout

class OverlayService : Service() {
    private var windowManager: WindowManager? = null
    private var overlay: FrameLayout? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        removeOverlay()
        val position = (intent?.getIntExtra("position", 50) ?: 50).coerceIn(0, 100)
        val width = (intent?.getIntExtra("width", 12) ?: 12).coerceIn(1, 100)
        val opacity = (intent?.getIntExtra("opacity", 100) ?: 100).coerceIn(0, 100)
        val colorName = intent?.getStringExtra("color") ?: "Black"
        val orientation = intent?.getStringExtra("orientation") ?: "vertical"
        val color = when (colorName) {
            "White" -> Color.WHITE
            "Green" -> Color.GREEN
            "Orange" -> 0xFFFF9800.toInt()
            "Magenta" -> Color.MAGENTA
            else -> Color.BLACK
        }
        val overlayColor = Color.argb(
            (255 * opacity / 100),
            Color.red(color),
            Color.green(color),
            Color.blue(color)
        )

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val strip = FrameLayout(this).apply { setBackgroundColor(overlayColor) }
        val metrics = resources.displayMetrics
        val offset = if (orientation == "horizontal")
            metrics.heightPixels * position / 100
        else
            metrics.widthPixels * position / 100
        val maxX = (metrics.widthPixels - width).coerceAtLeast(0)
        val maxY = (metrics.heightPixels - width).coerceAtLeast(0)
        val params = WindowManager.LayoutParams(
            if (orientation == "vertical") width else WindowManager.LayoutParams.MATCH_PARENT,
            if (orientation == "horizontal") width else WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.LEFT
            x = if (orientation == "vertical") offset.coerceIn(0, maxX) else 0
            y = if (orientation == "horizontal") offset.coerceIn(0, maxY) else 0
        }
        overlay = strip
        windowManager?.addView(strip, params)
        return START_NOT_STICKY
    }

    private fun removeOverlay() {
        overlay?.let { view -> try { windowManager?.removeView(view) } catch (_: Exception) {} }
        overlay = null
    }

    override fun onDestroy() { removeOverlay(); super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null
}
