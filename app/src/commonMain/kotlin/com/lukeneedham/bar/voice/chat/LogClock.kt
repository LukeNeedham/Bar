package com.lukeneedham.bar.voice.chat

/** The time as the conversation log writes it. */
interface LogClock {
    fun nowMs(): Long
}
