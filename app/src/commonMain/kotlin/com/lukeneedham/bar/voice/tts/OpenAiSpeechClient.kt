package com.lukeneedham.bar.voice.tts

import io.ktor.client.HttpClient

/** The OpenAI voice (`/audio/speech`). */
class OpenAiSpeechClient(private val client: HttpClient) : SpeechSynthesizer {
    override suspend fun synthesize(text: String, voice: VoiceSelection): SynthesisResult =
        SpeechCall.send(client, OpenAiSpeechRequests.build(text, voice), SpeechAudioFormat.Mp3, "OpenAiVoice")
}
