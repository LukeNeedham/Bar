package com.lukeneedham.bar.voice.tts

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** The body of `POST /audio/speech`. */
@Serializable
data class OpenAiSpeechBodyDto(
    val model: String,
    val input: String,
    val voice: String,
    @SerialName("response_format") val responseFormat: String,
)
