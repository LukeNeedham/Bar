package com.lukeneedham.bar.voice.whisper

import com.lukeneedham.bar.voice.bike.BikeSettings

/** Where and how a recording is sent: the settings with their defaults filled in. */
data class WhisperEndpoint(
    val baseUrl: String,
    val model: String,
    val apiKey: String,
    /** An ISO 639-1 code such as `en`, or null for automatic: forcing a language mangles the others. */
    val language: String?,
)

/** The endpoint of the selected speech service. */
fun BikeSettings.toWhisperEndpoint() = WhisperEndpoint(
    baseUrl = activeProfile.baseUrl.trim().ifEmpty { whisperProvider.defaultBaseUrl }.trimEnd('/'),
    model = activeProfile.model.trim().ifEmpty { whisperProvider.defaultModel },
    apiKey = activeProfile.apiKey.trim(),
    language = whisperLanguage.trim().ifEmpty { null },
)
