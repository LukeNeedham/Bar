package com.lukeneedham.bar.voice

/**
 * Lets a tap through only when it does not follow the one before it too closely: a double tap on the mic of the bar is one tap, not two.
 * A tap that is turned away does not start the time again, so the next one that is not close to the last that counted goes through.
 */
class TapGuard(private val nowMillis: () -> Long, private val guardMillis: Long = defaultGuardMillis) {
    private var lastTapAt: Long? = null

    /** True when the tap counts. */
    fun accept(): Boolean {
        val now = nowMillis()
        val last = lastTapAt
        if (last != null && now - last < guardMillis) return false
        lastTapAt = now
        return true
    }

    companion object {
        const val defaultGuardMillis = 500L
    }
}
