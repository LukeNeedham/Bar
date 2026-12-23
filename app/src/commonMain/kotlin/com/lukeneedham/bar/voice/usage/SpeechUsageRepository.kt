package com.lukeneedham.bar.voice.usage

import kotlinx.coroutines.flow.Flow

/** Keeps the totals of what the speech services were used for, per model. */
interface SpeechUsageRepository {
    val totals: Flow<List<SpeechUsageTotal>>

    suspend fun add(call: SpeechCall)

    suspend fun reset()
}
