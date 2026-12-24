package com.lukeneedham.bar.voice.llm

interface LlmClient {
    /** Sends a request that fits no command of the book, with the tools of [VoiceTools]: the model calls one or answers in words. */
    suspend fun route(transcript: String): LlmRoute

    /**
     * One plain question to the language model: the [system] prompt and the [text], no tools, and nothing remembered or logged (Dictate
     * uses it to tidy a transcript). Null when no language model is set up, the call fails or times out, or it answers nothing.
     */
    suspend fun complete(system: String, text: String): String?

    /** Forgets the conversation so far: the next request starts a new topic. */
    fun newConversation()
}
