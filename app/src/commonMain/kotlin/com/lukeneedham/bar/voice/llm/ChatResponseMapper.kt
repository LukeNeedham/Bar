package com.lukeneedham.bar.voice.llm

/** The text of the first choice, or null when the response holds none. */
internal fun ChatResponseDto.toReply(): String? =
    choices?.firstNotNullOfOrNull { it.message?.content?.trim()?.ifEmpty { null } }

/** The first tool the model called, else its words. Null when the response holds neither. */
internal fun ChatResponseDto.toRoute(): LlmRoute? {
    val message = choices?.firstNotNullOfOrNull { it.message } ?: return null
    val call = message.toolCalls?.firstNotNullOfOrNull { it.function?.takeIf { function -> !function.name.isNullOrBlank() } }
    if (call != null) return LlmRoute.ToolCall(call.name.orEmpty(), call.arguments?.takeIf { it.isNotBlank() } ?: "{}")
    return toReply()?.let { LlmRoute.Reply(it) }
}
