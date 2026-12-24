package com.lukeneedham.bar.voice.tts

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** The body of `POST /v1/text-to-speech/{voice_id}`. */
@Serializable
data class ElevenLabsSpeechBodyDto(
    val text: String,
    @SerialName("model_id") val modelId: String,
)
