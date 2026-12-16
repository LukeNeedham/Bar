package com.lukeneedham.bar.nicknames

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.nicknamesDataStore by preferencesDataStore(name = "nicknames")

class DataStoreNicknameRepository(private val context: Context) : NicknameRepository {

    override val nicknames: Flow<Map<String, String>> = context.nicknamesDataStore.data.map { NicknameMapCodec.decode(it[nicknamesKey]) }

    override suspend fun set(packageName: String, text: String) {
        context.nicknamesDataStore.edit { preferences ->
            val saved = NicknameMapCodec.decode(preferences[nicknamesKey])
            preferences[nicknamesKey] = NicknameMapCodec.encode(if (text.isBlank()) saved - packageName else saved + (packageName to text))
        }
    }

    private companion object {
        val nicknamesKey = stringPreferencesKey("nicknames")
    }
}
