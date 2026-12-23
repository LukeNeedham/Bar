package com.lukeneedham.bar.voice.usage

import com.lukeneedham.bar.voice.whisper.WhisperProvider
import kotlinx.serialization.Serializable

/** Everything one model of one speech service has been used for so far. */
@Serializable
data class SpeechUsageTotal(
    val provider: WhisperProvider,
    val model: String,
    val requests: Int = 0,
    val audioSeconds: Double = 0.0,
    val inputTokens: Long = 0,
    val outputTokens: Long = 0,
    /** The estimated cost of the calls whose price was known. */
    val costUsd: Double = 0.0,
    /** Whether some calls had no known price, so that [costUsd] is lower than the real cost. */
    val hasUnpricedCalls: Boolean = false,
) {
    operator fun plus(call: SpeechCall) = copy(
        requests = requests + 1,
        audioSeconds = audioSeconds + call.audioSeconds,
        inputTokens = inputTokens + (call.inputTokens ?: 0),
        outputTokens = outputTokens + (call.outputTokens ?: 0),
        costUsd = costUsd + (call.costUsd ?: 0.0),
        hasUnpricedCalls = hasUnpricedCalls || call.costUsd == null,
    )

    companion object {
        /** The total of [call] alone: where a model is used for the first time. */
        fun of(call: SpeechCall) = SpeechUsageTotal(call.provider, call.model) + call
    }
}
