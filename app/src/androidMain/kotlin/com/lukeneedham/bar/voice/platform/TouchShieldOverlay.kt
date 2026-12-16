package com.lukeneedham.bar.voice.platform

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import com.lukeneedham.common.logger.Logger

/**
 * A black window over everything that takes every touch, while Signal is driven by the accessibility service. The fail-safe: two fingers held
 * for three seconds cancel the handoff.
 */
class TouchShieldOverlay(private val context: Context, handoff: SignalHandoff) {

    private val windowManager = context.getSystemService(WindowManager::class.java)
    private val exitGesture = ExitGesture { handoff.finish(false) }
    private var view: View? = null

    @Suppress("DEPRECATION")
    fun show() {
        if (view != null) return
        val shield = object : View(context) {
            override fun onTouchEvent(event: MotionEvent): Boolean {
                exitGesture.onTouch(event)
                return true
            }
        }
        shield.setBackgroundColor(Color.BLACK)
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_SYSTEM_ALERT
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
            PixelFormat.OPAQUE,
        )
        params.screenBrightness = 0.01f
        try {
            windowManager.addView(shield, params)
            view = shield
        } catch (e: Exception) {
            Logger.e("Could not show the touch shield", e, tag = "BikeMode")
        }
    }

    fun hide() {
        val shield = view ?: return
        view = null
        try {
            windowManager.removeView(shield)
        } catch (e: Exception) {
            Logger.w("The touch shield was already gone", e, tag = "BikeMode")
        }
    }
}
