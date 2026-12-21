package com.lukeneedham.bar.voice.whisper

import kotlinx.serialization.Serializable

/** The answer of an OpenAI-compatible transcription endpoint: `{"text": "..."}`, or `{"error": {"message": "..."}}`. */
@Serializable
data class TranscriptionDto(
    val text: String? = null,
    val error: TranscriptionErrorDto? = null,
)

@Serializable
data class TranscriptionErrorDto(
    val message: String? = null,
)
