package com.lukeneedham.bar.voice.platform

import android.os.SystemClock

/**
 * Tells the accessibility service that a WhatsApp call was just asked for, so that it confirms the "Call?" dialog that WhatsApp shows. Open for
 * a few seconds only: outside that window the service does nothing in WhatsApp.
 */
class WhatsAppCallHandoff {

    @Volatile
    private var openUntil = 0L

    /** Changes with every request, so that the service looks again for the dialog. */
    @Volatile
    var requestId: Int = 0
        private set

    fun begin() {
        openUntil = SystemClock.elapsedRealtime() + windowMs
        requestId++
    }

    val isOpen: Boolean
        get() = SystemClock.elapsedRealtime() < openUntil

    fun finish() {
        openUntil = 0L
    }

    private companion object {
        const val windowMs = 15_000L
    }
}
