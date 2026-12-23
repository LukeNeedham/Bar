package com.lukeneedham.bar.voice.whisper

/** The speech services with a saved set of credentials each, so that switching is one tap. */
enum class WhisperProvider(val defaultBaseUrl: String, val defaultModel: String) {
    Groq("https://api.groq.com/openai/v1", "whisper-large-v3-turbo"),
    OpenAi("https://api.openai.com/v1", "gpt-4o-transcribe"),
}
