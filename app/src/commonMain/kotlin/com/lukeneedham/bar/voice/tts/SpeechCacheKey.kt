package com.lukeneedham.bar.voice.tts

/** What a cached clip is for: the same text, spoken by the same voice. The key of the account is not in it: the voice is what matters. */
object SpeechCacheKey {
    private const val separator = "\u0001"

    fun of(text: String, voice: VoiceSelection): String {
        val resolved = voice.resolved()
        return listOf(resolved.provider.name, resolved.baseUrl, resolved.model, resolved.voice, text).joinToString(separator)
    }
}
