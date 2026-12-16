package com.lukeneedham.bar.voice.llm

import kotlinx.serialization.Serializable

@Serializable
data class ChatResponseDto(
    val choices: List<ChatChoiceDto>? = null,
)
