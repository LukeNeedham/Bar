package com.lukeneedham.bar.voice.usage

import com.lukeneedham.bar.voice.whisper.TranscriptionUsageDto
import kotlin.math.max

/**
 * Estimates what a call cost from what the service reported and the prices below. The services do not return a cost, and these prices are
 * written here by hand: they can be out of date, so the result is only an estimate. Null for a model whose price is not listed.
 */
class SpeechPricing {

    private sealed interface Price {
        /** Priced per million tokens: audio and text in, and text out. */
        data class Tokens(val audioInPerMillion: Double, val textInPerMillion: Double, val outPerMillion: Double) : Price

        data class PerMinute(val usd: Double) : Price

        /** Billed by the hour of audio, with at least [minSeconds] billed for each request. */
        data class PerHour(val usd: Double, val minSeconds: Double) : Price
    }

    fun costUsd(model: String, audioSeconds: Double, usage: TranscriptionUsageDto?): Double? {
        val price = prices[model.trim().lowercase()] ?: return null
        val seconds = usage?.seconds ?: audioSeconds
        return when (price) {
            is Price.PerMinute -> seconds / 60.0 * price.usd
            is Price.PerHour -> max(seconds, price.minSeconds) / 3600.0 * price.usd
            is Price.Tokens -> tokenCost(price, usage)
        }
    }

    private fun tokenCost(price: Price.Tokens, usage: TranscriptionUsageDto?): Double? {
        val input = usage?.inputTokens ?: return null
        val output = usage.outputTokens ?: 0L
        val audio = usage.inputTokenDetails?.audioTokens ?: input
        val text = usage.inputTokenDetails?.textTokens ?: (input - audio)
        return (audio * price.audioInPerMillion + text * price.textInPerMillion + output * price.outPerMillion) / 1_000_000.0
    }

    private companion object {
        val prices: Map<String, Price> = mapOf(
            "gpt-4o-transcribe" to Price.Tokens(audioInPerMillion = 6.0, textInPerMillion = 2.5, outPerMillion = 10.0),
            "gpt-4o-mini-transcribe" to Price.Tokens(audioInPerMillion = 3.0, textInPerMillion = 1.25, outPerMillion = 5.0),
            "whisper-1" to Price.PerMinute(0.006),
            "whisper-large-v3-turbo" to Price.PerHour(0.04, minSeconds = 10.0),
            "whisper-large-v3" to Price.PerHour(0.111, minSeconds = 10.0),
            "distil-whisper-large-v3-en" to Price.PerHour(0.02, minSeconds = 10.0),
        )
    }
}
