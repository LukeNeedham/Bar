package com.lukeneedham.bar.voice.tts

/** `POST {base}/text-to-speech/{voice_id}` with an `xi-api-key` header; the format is asked as mp3 in the query. */
object ElevenLabsSpeechRequests {
    private const val outputFormat = "mp3_44100_128"

    fun build(text: String, voice: VoiceSelection): SpeechRequest {
        val resolved = voice.resolved()
        val body = ElevenLabsSpeechBodyDto(text = text, modelId = resolved.model)
        return SpeechRequest(
            url = resolved.baseUrl + "/text-to-speech/" + resolved.voice + "?output_format=" + outputFormat,
            headers = mapOf("xi-api-key" to resolved.apiKey),
            body = SpeechJson.json.encodeToString(ElevenLabsSpeechBodyDto.serializer(), body),
        )
    }
}
