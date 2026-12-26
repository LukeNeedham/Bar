package com.lukeneedham.bar.voice.tts

import io.ktor.client.HttpClient

/** The ElevenLabs voice (`/text-to-speech/{voice_id}`). */
class ElevenLabsSpeechClient(private val client: HttpClient) : SpeechSynthesizer {
    override suspend fun synthesize(text: String, voice: VoiceSelection): SynthesisResult =
        SpeechCall.send(client, ElevenLabsSpeechRequests.build(text, voice), SpeechAudioFormat.Mp3, "ElevenLabsVoice")
}
