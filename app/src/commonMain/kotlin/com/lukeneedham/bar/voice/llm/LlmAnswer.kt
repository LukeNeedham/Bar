package com.lukeneedham.bar.voice.llm

sealed interface LlmAnswer {
    data class Reply(val text: String) : LlmAnswer
    data object NotConfigured : LlmAnswer
    data object Failed : LlmAnswer
}
