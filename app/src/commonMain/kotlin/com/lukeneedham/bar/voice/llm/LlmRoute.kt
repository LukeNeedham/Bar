package com.lukeneedham.bar.voice.llm

/** What the language model made of a request that fits no command of the command book. */
sealed interface LlmRoute {
    /** It chose the tool [name], with [argumentsJson] as its arguments (a JSON object, as text). */
    data class ToolCall(val name: String, val argumentsJson: String) : LlmRoute

    /** It answered in words. */
    data class Reply(val text: String) : LlmRoute
    data object NotConfigured : LlmRoute
    data object Failed : LlmRoute
}
