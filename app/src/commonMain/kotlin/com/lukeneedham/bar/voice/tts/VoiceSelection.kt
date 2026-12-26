package com.lukeneedham.bar.voice.tts

/** A cloud voice as the settings hold it: blanks mean the provider's default. */
data class VoiceSelection(
    val provider: VoiceProvider,
    val baseUrl: String,
    val apiKey: String,
    val model: String,
    /** A voice name, or for ElevenLabs a voice id. */
    val voice: String,
) {
    /** The same voice with every blank filled from the provider's defaults, and the address without a trailing slash. */
    fun resolved(): VoiceSelection = copy(
        baseUrl = baseUrl.trim().ifEmpty { provider.defaultBaseUrl }.trimEnd('/'),
        apiKey = apiKey.trim(),
        model = model.trim().ifEmpty { provider.defaultModel },
        voice = voice.trim().ifEmpty { provider.defaultVoice },
    )
}
