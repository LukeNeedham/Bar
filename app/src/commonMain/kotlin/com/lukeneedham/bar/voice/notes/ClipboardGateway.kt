package com.lukeneedham.bar.voice.notes

/** Puts text on the clipboard of the phone. */
interface ClipboardGateway {
    fun copy(text: String)
}
