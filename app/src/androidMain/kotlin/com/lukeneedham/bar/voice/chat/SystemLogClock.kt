package com.lukeneedham.bar.voice.chat

/** The clock of the phone. */
class SystemLogClock : LogClock {
    override fun nowMs(): Long = System.currentTimeMillis()
}
