package com.lukeneedham.bar.voice.llm

interface LlmClient {
    /** Sends the transcript, as text only, and returns the spoken-friendly reply. */
    suspend fun ask(transcript: String): LlmAnswer

    /** Sends a request that fits no command of the book, with the tools of [VoiceTools]: the model calls one or answers in words. */
    suspend fun route(transcript: String): LlmRoute

    /** Forgets the conversation so far: the next request starts a new topic. */
    fun newConversation()
}
