package com.lukeneedham.bar.voice.llm

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

/** A tool that the model may call, in the OpenAI chat completion format. */
@Serializable
data class ToolDto(
    val type: String? = null,
    val function: ToolFunctionDto? = null,
)

/** [parameters] is a JSON schema of an object. */
@Serializable
data class ToolFunctionDto(
    val name: String? = null,
    val description: String? = null,
    val parameters: JsonObject? = null,
)
