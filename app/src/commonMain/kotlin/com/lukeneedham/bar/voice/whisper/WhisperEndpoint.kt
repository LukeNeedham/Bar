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

fun BikeSettings.toWhisperEndpoint() = WhisperEndpoint(
    baseUrl = whisperBaseUrl.trim().ifEmpty { WhisperConfig.defaultBaseUrl }.trimEnd('/'),
    model = whisperModel.trim().ifEmpty { WhisperConfig.defaultModel },
    apiKey = whisperApiKey.trim(),
    language = whisperLanguage.trim().ifEmpty { null },
)
