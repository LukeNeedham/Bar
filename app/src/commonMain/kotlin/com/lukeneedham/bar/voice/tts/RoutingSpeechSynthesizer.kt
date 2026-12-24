package com.lukeneedham.bar.voice.tts

import io.ktor.client.HttpClient

/** Hands each text to the client of the provider of the chosen voice. */
class RoutingSpeechSynthesizer(private val clients: Map<VoiceProvider, SpeechSynthesizer>) : SpeechSynthesizer {

    override suspend fun synthesize(text: String, voice: VoiceSelection): SynthesisResult {
        val client = clients[voice.provider] ?: return SynthesisResult.Failed("No client for ${voice.provider}")
        return client.synthesize(text, voice)
    }

    companion object {
        /** One client for every provider of [VoiceProvider]. */
        fun create(http: HttpClient): RoutingSpeechSynthesizer =
            RoutingSpeechSynthesizer(VoiceProvider.entries.associateWith { it.createClient(http) })
    }
}
