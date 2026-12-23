package com.lukeneedham.bar.voice.whisper

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** The answer of an OpenAI-compatible transcription endpoint: `{"text": "..."}`, or `{"error": {"message": "..."}}`. */
@Serializable
data class TranscriptionDto(
    val text: String? = null,
    val error: TranscriptionErrorDto? = null,
    val usage: TranscriptionUsageDto? = null,
)

@Serializable
data class TranscriptionErrorDto(
    val message: String? = null,
)

/** What the service says the call used: tokens (the GPT-4o models) or seconds of audio (the Whisper models); Groq reports none. */
@Serializable
data class TranscriptionUsageDto(
    val seconds: Double? = null,
    @SerialName("input_tokens") val inputTokens: Long? = null,
    @SerialName("output_tokens") val outputTokens: Long? = null,
    @SerialName("input_token_details") val inputTokenDetails: TranscriptionInputTokensDto? = null,
)

@Serializable
data class TranscriptionInputTokensDto(
    @SerialName("audio_tokens") val audioTokens: Long? = null,
    @SerialName("text_tokens") val textTokens: Long? = null,
)
