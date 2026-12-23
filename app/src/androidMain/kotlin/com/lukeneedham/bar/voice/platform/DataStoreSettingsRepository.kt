package com.lukeneedham.bar.voice.platform

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lukeneedham.bar.voice.bike.BikeSettings
import com.lukeneedham.bar.voice.bike.SettingsRepository
import com.lukeneedham.bar.voice.whisper.MicSource
import com.lukeneedham.bar.voice.whisper.SpeechEngine
import com.lukeneedham.bar.voice.whisper.WhisperProfile
import com.lukeneedham.bar.voice.whisper.WhisperProvider
import kotlinx.coroutines.flow.first

private val Context.settingsDataStore by preferencesDataStore(name = "bike_settings")

class DataStoreSettingsRepository(private val context: Context) : SettingsRepository {

    override suspend fun load(): BikeSettings {
        val preferences = context.settingsDataStore.data.first()
        val base = BikeSettings(
            aliasesText = preferences[aliasesKey].orEmpty(),
            llmEndpoint = preferences[endpointKey].orEmpty(),
            llmApiKey = preferences[apiKeyKey].orEmpty(),
            llmModel = preferences[modelKey].orEmpty(),
            spotifyClientId = preferences[spotifyClientIdKey].orEmpty(),
            whisperProvider = enumOf(preferences[providerKey], WhisperProvider.Groq),
            groqProfile = profile(preferences, groqKeys),
            openAiProfile = profile(preferences, openAiKeys),
            micSource = enumOf(preferences[micSourceKey], MicSource.VoiceRecognition),
            whisperLanguage = preferences[whisperLanguageKey].orEmpty(),
            commandEngine = enumOf(preferences[commandEngineKey], SpeechEngine.Whisper),
            dictateEngine = enumOf(preferences[dictateEngineKey], SpeechEngine.Whisper),
        )
        return if (preferences[providerKey] == null) withLegacyWhisper(base, preferences) else base
    }

    override suspend fun save(settings: BikeSettings) {
        context.settingsDataStore.edit {
            it[aliasesKey] = settings.aliasesText
            it[endpointKey] = settings.llmEndpoint
            it[apiKeyKey] = settings.llmApiKey
            it[modelKey] = settings.llmModel
            it[spotifyClientIdKey] = settings.spotifyClientId
            it[providerKey] = settings.whisperProvider.name
            write(it, groqKeys, settings.groqProfile)
            write(it, openAiKeys, settings.openAiProfile)
            it[micSourceKey] = settings.micSource.name
            it[whisperLanguageKey] = settings.whisperLanguage
            it[commandEngineKey] = settings.commandEngine.name
            it[dictateEngineKey] = settings.dictateEngine.name
        }
    }

    /** The first builds had one set of credentials: it goes to the service its address names, and that service is selected. */
    private fun withLegacyWhisper(base: BikeSettings, preferences: Preferences): BikeSettings {
        val legacy = WhisperProfile(
            baseUrl = preferences[legacyBaseUrlKey].orEmpty(),
            model = preferences[legacyModelKey].orEmpty(),
            apiKey = preferences[legacyApiKeyKey].orEmpty(),
        )
        if (legacy == WhisperProfile()) return base
        return if (legacy.baseUrl.contains("openai.com")) {
            base.copy(whisperProvider = WhisperProvider.OpenAi, openAiProfile = legacy)
        } else {
            base.copy(whisperProvider = WhisperProvider.Groq, groqProfile = legacy)
        }
    }

    private fun profile(preferences: Preferences, keys: ProfileKeys) = WhisperProfile(
        baseUrl = preferences[keys.baseUrl].orEmpty(),
        model = preferences[keys.model].orEmpty(),
        apiKey = preferences[keys.apiKey].orEmpty(),
    )

    private fun write(preferences: MutablePreferences, keys: ProfileKeys, profile: WhisperProfile) {
        preferences[keys.baseUrl] = profile.baseUrl
        preferences[keys.model] = profile.model
        preferences[keys.apiKey] = profile.apiKey
    }

    private inline fun <reified T : Enum<T>> enumOf(name: String?, default: T): T =
        enumValues<T>().firstOrNull { it.name == name } ?: default

    private class ProfileKeys(prefix: String) {
        val baseUrl = stringPreferencesKey("${prefix}_base_url")
        val model = stringPreferencesKey("${prefix}_model")
        val apiKey = stringPreferencesKey("${prefix}_api_key")
    }

    private companion object {
        val aliasesKey = stringPreferencesKey("aliases")
        val endpointKey = stringPreferencesKey("llm_endpoint")
        val apiKeyKey = stringPreferencesKey("llm_api_key")
        val modelKey = stringPreferencesKey("llm_model")
        val spotifyClientIdKey = stringPreferencesKey("spotify_client_id")
        val providerKey = stringPreferencesKey("whisper_provider")
        val groqKeys = ProfileKeys("groq")
        val openAiKeys = ProfileKeys("openai")
        val micSourceKey = stringPreferencesKey("mic_source")
        val whisperLanguageKey = stringPreferencesKey("whisper_language")
        val commandEngineKey = stringPreferencesKey("command_engine")
        val dictateEngineKey = stringPreferencesKey("dictate_engine")
        val legacyBaseUrlKey = stringPreferencesKey("whisper_base_url")
        val legacyModelKey = stringPreferencesKey("whisper_model")
        val legacyApiKeyKey = stringPreferencesKey("whisper_api_key")
    }
}
