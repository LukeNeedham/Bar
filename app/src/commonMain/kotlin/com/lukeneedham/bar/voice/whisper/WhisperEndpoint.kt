package com.lukeneedham.bar.voice.whisper

/** Where and how a recording is sent: the active speech model with its account's address and key (see `ModelResolver`). */
data class WhisperEndpoint(
    val provider: WhisperProvider,
    val baseUrl: String,
    val model: String,
    val apiKey: String,
    /** An ISO 639-1 code such as `en`, or null for automatic: forcing a language mangles the others. */
    val language: String?,
)
