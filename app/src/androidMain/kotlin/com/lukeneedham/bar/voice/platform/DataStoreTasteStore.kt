package com.lukeneedham.bar.voice.platform

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lukeneedham.bar.voice.taste.MusicTaste
import com.lukeneedham.bar.voice.taste.TasteCodec
import com.lukeneedham.bar.voice.taste.TasteStore
import kotlinx.coroutines.flow.first

private val Context.tasteDataStore by preferencesDataStore(name = "music_taste")

/** Keeps the user's music (top artists and songs, recent songs) between runs. */
class DataStoreTasteStore(private val context: Context) : TasteStore {

    override suspend fun load(): MusicTaste = TasteCodec.decode(context.tasteDataStore.data.first()[tasteKey])

    override suspend fun save(taste: MusicTaste) {
        context.tasteDataStore.edit { it[tasteKey] = TasteCodec.encode(taste) }
    }

    private companion object {
        val tasteKey = stringPreferencesKey("taste")
    }
}
