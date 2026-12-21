package com.lukeneedham.bar.voice.platform

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lukeneedham.bar.voice.bike.BikeSettings
import com.lukeneedham.bar.voice.bike.SettingsRepository
import com.lukeneedham.bar.voice.whisper.SpeechEngine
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
            whisperBaseUrl = preferences[whisperBaseUrlKey].orEmpty(),
            whisperModel = preferences[whisperModelKey].orEmpty(),
            whisperApiKey = preferences[whisperApiKeyKey].orEmpty(),
            whisperLanguage = preferences[whisperLanguageKey].orEmpty(),
            commandEngine = engine(preferences[commandEngineKey]),
            dictateEngine = engine(preferences[dictateEngineKey]),
        )
    }

    override suspend fun save(settings: BikeSettings) {
        context.settingsDataStore.edit {
            it[aliasesKey] = settings.aliasesText
            it[endpointKey] = settings.llmEndpoint
            it[apiKeyKey] = settings.llmApiKey
            it[modelKey] = settings.llmModel
            it[spotifyClientIdKey] = settings.spotifyClientId
            it[whisperBaseUrlKey] = settings.whisperBaseUrl
            it[whisperModelKey] = settings.whisperModel
            it[whisperApiKeyKey] = settings.whisperApiKey
            it[whisperLanguageKey] = settings.whisperLanguage
            it[commandEngineKey] = settings.commandEngine.name
            it[dictateEngineKey] = settings.dictateEngine.name
        }
    }

    private fun engine(name: String?) = SpeechEngine.entries.firstOrNull { it.name == name } ?: SpeechEngine.Whisper

    private companion object {
        val aliasesKey = stringPreferencesKey("aliases")
        val endpointKey = stringPreferencesKey("llm_endpoint")
        val apiKeyKey = stringPreferencesKey("llm_api_key")
        val modelKey = stringPreferencesKey("llm_model")
        val spotifyClientIdKey = stringPreferencesKey("spotify_client_id")
        val whisperBaseUrlKey = stringPreferencesKey("whisper_base_url")
        val whisperModelKey = stringPreferencesKey("whisper_model")
        val whisperApiKeyKey = stringPreferencesKey("whisper_api_key")
        val whisperLanguageKey = stringPreferencesKey("whisper_language")
        val commandEngineKey = stringPreferencesKey("command_engine")
        val dictateEngineKey = stringPreferencesKey("dictate_engine")
    }
}
