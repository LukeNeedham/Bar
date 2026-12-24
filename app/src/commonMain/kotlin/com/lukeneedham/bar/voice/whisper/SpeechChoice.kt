package com.lukeneedham.bar.voice.whisper

/** The speech model picked by hand on the voice test page: exactly this one runs, with no fallback to another. */
data class SpeechChoice(
    val modelId: String,
    /** The name the user gave the model. */
    val name: String,
    /** The phone's own recognizer, with no network. */
    val isOnDevice: Boolean,
)
