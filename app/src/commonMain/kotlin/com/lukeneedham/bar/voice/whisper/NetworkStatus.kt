package com.lukeneedham.bar.voice.whisper

interface NetworkStatus {
    /** Whether the phone has a connection to the internet right now. */
    fun isOnline(): Boolean
}
