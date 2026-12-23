package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.usage.SpeechCall
import com.lukeneedham.bar.voice.usage.SpeechUsageLedger
import com.lukeneedham.bar.voice.usage.SpeechUsageRepository
import com.lukeneedham.bar.voice.usage.SpeechUsageTotal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** The usage totals in memory. */
internal class FakeSpeechUsage : SpeechUsageRepository {
    private val all = MutableStateFlow<List<SpeechUsageTotal>>(emptyList())
    override val totals: StateFlow<List<SpeechUsageTotal>> = all

    override suspend fun add(call: SpeechCall) {
        all.value = SpeechUsageLedger.add(all.value, call)
    }

    override suspend fun reset() {
        all.value = emptyList()
    }
}
