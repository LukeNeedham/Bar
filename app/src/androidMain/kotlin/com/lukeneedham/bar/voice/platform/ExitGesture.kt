package com.lukeneedham.bar.voice.platform

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent

/**
 * Two fingers held on the screen for [holdMs]: a deliberate gesture that a pocket does not make.
 * While the fingers are down, [onProgress] gets how far the hold has come (0 to 1) from the same clock that decides when to exit, and 0 again
 * when the hold is let go of.
 */
class ExitGesture(
    private val onProgress: (Float) -> Unit = {},
    private val onExit: () -> Unit,
) {

    private val handler = Handler(Looper.getMainLooper())
    private var startedAt = notStarted

    private val tick = object : Runnable {
        override fun run() {
            val progress = ((SystemClock.uptimeMillis() - startedAt).toFloat() / holdMs).coerceIn(0f, 1f)
            if (progress >= 1f) {
                stop()
                onExit()
            } else {
                onProgress(progress)
                handler.postDelayed(this, tickMs)
            }
        }
    }

    fun onTouch(event: MotionEvent) {
        when (event.actionMasked) {
            MotionEvent.ACTION_POINTER_DOWN -> if (event.pointerCount >= 2 && startedAt == notStarted) {
                startedAt = SystemClock.uptimeMillis()
                handler.post(tick)
            }

            MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> stop()
        }
    }

    private fun stop() {
        handler.removeCallbacks(tick)
        if (startedAt != notStarted) onProgress(0f)
        startedAt = notStarted
    }

    private companion object {
        const val holdMs = 3000L
        const val tickMs = 33L
        const val notStarted = -1L
    }
}
