package com.lukeneedham.bar.voice.usage

import com.lukeneedham.bar.voice.whisper.WhisperProvider

/** One call to a speech service that went through: what was sent and what the service reported. [costUsd] is an estimate, null when the model's price is not known. */
data class SpeechCall(
    val provider: WhisperProvider,
    val model: String,
    val audioSeconds: Double,
    /** Null when the service reports no tokens (it prices by the length of the audio). */
    val inputTokens: Long?,
    val outputTokens: Long?,
    val costUsd: Double?,
)
