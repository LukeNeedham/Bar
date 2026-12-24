package com.lukeneedham.bar.voice.llm

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** The body of an OpenAI style chat completion request, which most providers accept. */
@Serializable
data class ChatRequestDto(
    val model: String? = null,
    val messages: List<ChatMessageDto>? = null,
    @SerialName("max_tokens") val maxTokens: Int? = null,
    val tools: List<ToolDto>? = null,
)
