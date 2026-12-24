package com.lukeneedham.bar.voice.platform

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lukeneedham.bar.voice.models.LegacySettingsSource
import com.lukeneedham.bar.voice.models.ModelImport
import com.lukeneedham.bar.voice.models.ModelRepository
import com.lukeneedham.bar.voice.models.ModelsCodec
import com.lukeneedham.bar.voice.models.ModelsState
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

private val Context.modelsDataStore by preferencesDataStore(name = "models")

/**
 * The accounts, models and active choices, as JSON in a DataStore of their own. The first time it is read, the old model settings are imported
 * once (see [ModelImport]) and the marker is written; the old values are left where they are.
 */
class DataStoreModelRepository(
    private val context: Context,
    private val legacy: LegacySettingsSource,
) : ModelRepository {

    private var isImported = false

    override val state: Flow<ModelsState> = flow {
        importOnce()
        emitAll(context.modelsDataStore.data.map { ModelsCodec.decode(it[modelsKey]) ?: ModelsState() })
    }

    override suspend fun save(state: ModelsState) {
        importOnce()
        context.modelsDataStore.edit { it[modelsKey] = ModelsCodec.encode(state.normalized()) }
    }

    private suspend fun importOnce() {
        if (isImported) return
        context.modelsDataStore.edit { preferences ->
            if (preferences[importedKey] != importedValue) {
                val imported = ModelImport.from(legacy.read())
                preferences[modelsKey] = ModelsCodec.encode(imported)
                preferences[importedKey] = importedValue
                Logger.i("Imported ${imported.accounts.size} accounts and ${imported.models.size} models from the old settings", tag = "Models")
            }
        }
        isImported = true
    }

    private companion object {
        val modelsKey = stringPreferencesKey("models")
        val importedKey = stringPreferencesKey("imported_from_bike_settings")
        const val importedValue = "1"
    }
}
