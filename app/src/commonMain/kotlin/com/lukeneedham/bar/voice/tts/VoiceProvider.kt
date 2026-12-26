package com.lukeneedham.bar.voice.tts

import io.ktor.client.HttpClient

/**
 * The cloud voices. Adding a provider is one client class and one entry here: its defaults and how its client is made.
 * The phone's own voice is not a provider: it is what is used when no provider is chosen.
 */
enum class VoiceProvider(
    val defaultBaseUrl: String,
    val defaultModel: String,
    /** A voice name, or for ElevenLabs a voice id. */
    val defaultVoice: String,
    val createClient: (HttpClient) -> SpeechSynthesizer,
) {
    OpenAi("https://api.openai.com/v1", "gpt-4o-mini-tts", "coral", { OpenAiSpeechClient(it) }),
    ElevenLabs("https://api.elevenlabs.io/v1", "eleven_flash_v2_5", "21m00Tcm4TlvDq8ikWAM", { ElevenLabsSpeechClient(it) }),
}
