package com.lukeneedham.bar.voice.llm

import kotlinx.serialization.Serializable

@Serializable
data class ChatMessageDto(
    val role: String? = null,
    val content: String? = null,
)
