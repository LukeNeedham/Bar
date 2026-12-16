package com.lukeneedham.bar.voice.llm

interface LlmClient {
    /** Sends the transcript, as text only, and returns the spoken-friendly reply. */
    suspend fun ask(transcript: String): LlmAnswer
}
