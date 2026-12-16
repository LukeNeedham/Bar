package com.lukeneedham.bar.voice.platform

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lukeneedham.bar.voice.bike.BikeSettings
import com.lukeneedham.bar.voice.bike.SettingsRepository
import kotlinx.coroutines.flow.first

private val Context.settingsDataStore by preferencesDataStore(name = "bike_settings")

class DataStoreSettingsRepository(private val context: Context) : SettingsRepository {

    override suspend fun load(): BikeSettings {
        val preferences = context.settingsDataStore.data.first()
        return BikeSettings(
            aliasesText = preferences[aliasesKey].orEmpty(),
            llmEndpoint = preferences[endpointKey].orEmpty(),
            llmApiKey = preferences[apiKeyKey].orEmpty(),
            llmModel = preferences[modelKey].orEmpty(),
            spotifyClientId = preferences[spotifyClientIdKey].orEmpty(),
        )
    }

    override suspend fun save(settings: BikeSettings) {
        context.settingsDataStore.edit {
            it[aliasesKey] = settings.aliasesText
            it[endpointKey] = settings.llmEndpoint
            it[apiKeyKey] = settings.llmApiKey
            it[modelKey] = settings.llmModel
            it[spotifyClientIdKey] = settings.spotifyClientId
        }
    }

    private companion object {
        val aliasesKey = stringPreferencesKey("aliases")
        val endpointKey = stringPreferencesKey("llm_endpoint")
        val apiKeyKey = stringPreferencesKey("llm_api_key")
        val modelKey = stringPreferencesKey("llm_model")
        val spotifyClientIdKey = stringPreferencesKey("spotify_client_id")
    }
}
