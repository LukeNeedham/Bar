package com.lukeneedham.bar.voice.platform

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lukeneedham.bar.voice.usage.SpeechCall
import com.lukeneedham.bar.voice.usage.SpeechUsageLedger
import com.lukeneedham.bar.voice.usage.SpeechUsageRepository
import com.lukeneedham.bar.voice.usage.SpeechUsageTotal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.speechUsageDataStore by preferencesDataStore(name = "speech_usage")

class DataStoreSpeechUsageRepository(private val context: Context) : SpeechUsageRepository {

    override val totals: Flow<List<SpeechUsageTotal>> = context.speechUsageDataStore.data.map { SpeechUsageLedger.decode(it[totalsKey]) }

    override suspend fun add(call: SpeechCall) {
        context.speechUsageDataStore.edit { preferences ->
            preferences[totalsKey] = SpeechUsageLedger.encode(SpeechUsageLedger.add(SpeechUsageLedger.decode(preferences[totalsKey]), call))
        }
    }

    override suspend fun reset() {
        context.speechUsageDataStore.edit { it.remove(totalsKey) }
    }

    private companion object {
        val totalsKey = stringPreferencesKey("totals")
    }
}
