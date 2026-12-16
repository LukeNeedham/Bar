package com.lukeneedham.bar.voice.llm

import kotlinx.serialization.Serializable

@Serializable
data class ChatChoiceDto(
    val message: ChatMessageDto? = null,
)
