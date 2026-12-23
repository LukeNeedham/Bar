package com.lukeneedham.bar.voice.whisper

/** What the user saved for one [WhisperProvider]; an empty address or model is the provider's default. */
data class WhisperProfile(
    val baseUrl: String = "",
    val model: String = "",
    val apiKey: String = "",
)
