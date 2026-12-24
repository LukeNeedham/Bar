package com.lukeneedham.bar.voice.whisper

/** The kinds of speech service: the default address and model of each, and the name the usage ledger keeps its totals under. */
enum class WhisperProvider(val defaultBaseUrl: String, val defaultModel: String) {
    Groq("https://api.groq.com/openai/v1", "whisper-large-v3-turbo"),
    OpenAi("https://api.openai.com/v1", "gpt-4o-transcribe"),

    /** An OpenAI compatible endpoint of the user's own: it has no default address or model. */
    Custom("", ""),
}
