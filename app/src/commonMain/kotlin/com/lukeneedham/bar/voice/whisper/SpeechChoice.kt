package com.lukeneedham.bar.voice.whisper

/** The speech engine picked by hand on the voice test page: exactly this one runs, with no fallback to another. */
enum class SpeechChoice(val provider: WhisperProvider?) {
    OpenAi(WhisperProvider.OpenAi),
    Groq(WhisperProvider.Groq),

    /** The phone's own recognizer, with no network. */
    OnDevice(null),
}
