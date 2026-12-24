package com.lukeneedham.bar.voice.llm

import kotlinx.serialization.Serializable

/** A tool that the model chose to call. */
@Serializable
data class ToolCallDto(
    val function: ToolCallFunctionDto? = null,
)

/** [arguments] is a JSON object, as text. */
@Serializable
data class ToolCallFunctionDto(
    val name: String? = null,
    val arguments: String? = null,
)
