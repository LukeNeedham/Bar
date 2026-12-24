package com.lukeneedham.bar.voice.platform

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.lukeneedham.bar.voice.models.LegacyModelSettings
import com.lukeneedham.bar.voice.models.LegacySettingsSource
import com.lukeneedham.bar.voice.whisper.SpeechEngine
import com.lukeneedham.bar.voice.whisper.WhisperProfile
import com.lukeneedham.bar.voice.whisper.WhisperProvider
import kotlinx.coroutines.flow.first

/** Reads the model settings that earlier builds stored in the voice settings DataStore. Only reads: nothing is ever written or removed. */
class DataStoreLegacySettingsSource(private val context: Context) : LegacySettingsSource {

    override suspend fun read(): LegacyModelSettings {
        val preferences = context.settingsDataStore.data.first()
        val base = LegacyModelSettings(
            llmEndpoint = preferences[endpointKey].orEmpty(),
            llmApiKey = preferences[apiKeyKey].orEmpty(),
            llmModel = preferences[modelKey].orEmpty(),
            whisperProvider = enumOf(preferences[providerKey], WhisperProvider.Groq),
            groqProfile = profile(preferences, groqKeys),
            openAiProfile = profile(preferences, openAiKeys),
            commandEngine = enumOf(preferences[commandEngineKey], SpeechEngine.Whisper),
            dictateEngine = enumOf(preferences[dictateEngineKey], SpeechEngine.Whisper),
        )
        return if (preferences[providerKey] == null) withLegacyWhisper(base, preferences) else base
    }

    /** The first builds had one set of credentials: it goes to the service its address names, and that service is selected. */
    private fun withLegacyWhisper(base: LegacyModelSettings, preferences: Preferences): LegacyModelSettings {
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

    private inline fun <reified T : Enum<T>> enumOf(name: String?, default: T): T =
        enumValues<T>().firstOrNull { it.name == name } ?: default

    private class ProfileKeys(prefix: String) {
        val baseUrl = stringPreferencesKey("${prefix}_base_url")
        val model = stringPreferencesKey("${prefix}_model")
        val apiKey = stringPreferencesKey("${prefix}_api_key")
    }

    private companion object {
        val endpointKey = stringPreferencesKey("llm_endpoint")
        val apiKeyKey = stringPreferencesKey("llm_api_key")
        val modelKey = stringPreferencesKey("llm_model")
        val providerKey = stringPreferencesKey("whisper_provider")
        val groqKeys = ProfileKeys("groq")
        val openAiKeys = ProfileKeys("openai")
        val commandEngineKey = stringPreferencesKey("command_engine")
        val dictateEngineKey = stringPreferencesKey("dictate_engine")
        val legacyBaseUrlKey = stringPreferencesKey("whisper_base_url")
        val legacyModelKey = stringPreferencesKey("whisper_model")
        val legacyApiKeyKey = stringPreferencesKey("whisper_api_key")
    }
}
