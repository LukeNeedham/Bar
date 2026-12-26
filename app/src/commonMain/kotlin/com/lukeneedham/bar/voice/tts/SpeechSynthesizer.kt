package com.lukeneedham.bar.voice.tts

/** The port of the cloud voices: text in, audio out. One client per provider is behind it. Never throws. */
interface SpeechSynthesizer {
    suspend fun synthesize(text: String, voice: VoiceSelection): SynthesisResult
}
