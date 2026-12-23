package com.lukeneedham.bar.voice.usage

import com.lukeneedham.common.logger.Logger
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/** Adds calls to the list of totals, and turns the list into the text that is stored, and back. Never throws: text that cannot be read is an empty list. */
object SpeechUsageLedger {
    private val json = Json { ignoreUnknownKeys = true }
    private val serializer = ListSerializer(SpeechUsageTotal.serializer())

    /** [totals] with [call] added to the line of its model (a new line the first time), the lines in the order they were first used. */
    fun add(totals: List<SpeechUsageTotal>, call: SpeechCall): List<SpeechUsageTotal> {
        val existing = totals.firstOrNull { it.provider == call.provider && it.model == call.model }
            ?: return totals + SpeechUsageTotal.of(call)
        return totals.map { if (it === existing) it + call else it }
    }

    fun encode(totals: List<SpeechUsageTotal>): String = json.encodeToString(serializer, totals)

    fun decode(text: String?): List<SpeechUsageTotal> {
        if (text.isNullOrBlank()) return emptyList()
        return try {
            json.decodeFromString(serializer, text)
        } catch (e: Exception) {
            Logger.e("Could not read the speech usage", e, tag = "Whisper")
            emptyList()
        }
    }
}
