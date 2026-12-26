package com.lukeneedham.bar.voice.tts

/** `POST {base}/audio/speech` with a bearer key and the format asked as mp3. */
object OpenAiSpeechRequests {
    fun build(text: String, voice: VoiceSelection): SpeechRequest {
        val resolved = voice.resolved()
        val body = OpenAiSpeechBodyDto(
            model = resolved.model,
            input = text,
            voice = resolved.voice,
            responseFormat = "mp3",
        )
        return SpeechRequest(
            url = resolved.baseUrl + "/audio/speech",
            headers = mapOf("Authorization" to "Bearer ${resolved.apiKey}"),
            body = SpeechJson.json.encodeToString(OpenAiSpeechBodyDto.serializer(), body),
        )
    }
}
