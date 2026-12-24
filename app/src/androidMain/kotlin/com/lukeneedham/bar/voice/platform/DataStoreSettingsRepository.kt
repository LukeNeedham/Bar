package com.lukeneedham.bar.voice.platform

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lukeneedham.bar.voice.bike.BikeSettings
import com.lukeneedham.bar.voice.bike.SettingsRepository
import com.lukeneedham.bar.voice.dictation.DictationMode
import com.lukeneedham.bar.voice.whisper.MicSource
import kotlinx.coroutines.flow.first

/**
 * The one DataStore of the voice settings. It also still holds the model settings of earlier builds (the keys of [DataStoreLegacySettingsSource]):
 * they are never written or removed here, so the import into the models can be done again if it ever has to be.
 */
internal val Context.settingsDataStore by preferencesDataStore(name = "bike_settings")

class DataStoreSettingsRepository(private val context: Context) : SettingsRepository {

    override suspend fun load(): BikeSettings {
        val preferences = context.settingsDataStore.data.first()
        return BikeSettings(
            aliasesText = preferences[aliasesKey].orEmpty(),
            spotifyClientId = preferences[spotifyClientIdKey].orEmpty(),
            micSource = enumOf(preferences[micSourceKey], MicSource.VoiceRecognition),
            whisperLanguage = preferences[whisperLanguageKey].orEmpty(),
            isDictationStyleOn = preferences[dictationStyleOnKey] ?: true,
            dictationMode = enumOf(preferences[dictationModeKey], DictationMode.Informal),
            dictationStylePrompts = DictationMode.entries.associateWith { preferences[promptKey(it)].orEmpty() }.filterValues { it.isNotEmpty() },
        )
    }

    override suspend fun save(settings: BikeSettings) {
        context.settingsDataStore.edit {
            it[aliasesKey] = settings.aliasesText
            it[spotifyClientIdKey] = settings.spotifyClientId
            it[micSourceKey] = settings.micSource.name
            it[whisperLanguageKey] = settings.whisperLanguage
            it[dictationStyleOnKey] = settings.isDictationStyleOn
            it[dictationModeKey] = settings.dictationMode.name
            DictationMode.entries.forEach { mode -> it[promptKey(mode)] = settings.dictationStylePrompts[mode].orEmpty() }
        }
    }

    private inline fun <reified T : Enum<T>> enumOf(name: String?, default: T): T =
        enumValues<T>().firstOrNull { it.name == name } ?: default

    private companion object {
        val aliasesKey = stringPreferencesKey("aliases")
        val spotifyClientIdKey = stringPreferencesKey("spotify_client_id")
        val micSourceKey = stringPreferencesKey("mic_source")
        val whisperLanguageKey = stringPreferencesKey("whisper_language")
        val dictationStyleOnKey = booleanPreferencesKey("dictation_style_on")
        val dictationModeKey = stringPreferencesKey("dictation_mode")
        fun promptKey(mode: DictationMode) = stringPreferencesKey("dictation_style_prompt_${mode.name}")
    }
}
