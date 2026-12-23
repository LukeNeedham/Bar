package com.lukeneedham.bar.voice.whisper

import com.lukeneedham.bar.voice.bike.BikeSettings

/** Where and how a recording is sent: the settings with their defaults filled in. */
data class WhisperEndpoint(
    val provider: WhisperProvider,
    val baseUrl: String,
    val model: String,
    val apiKey: String,
    /** An ISO 639-1 code such as `en`, or null for automatic: forcing a language mangles the others. */
    val language: String?,
)

/** The endpoint of [provider], by default the selected speech service. */
fun BikeSettings.toWhisperEndpoint(provider: WhisperProvider = whisperProvider): WhisperEndpoint {
    val saved = profile(provider)
    return WhisperEndpoint(
        provider = provider,
        baseUrl = saved.baseUrl.trim().ifEmpty { provider.defaultBaseUrl }.trimEnd('/'),
        model = saved.model.trim().ifEmpty { provider.defaultModel },
        apiKey = saved.apiKey.trim(),
        language = whisperLanguage.trim().ifEmpty { null },
    )
}
