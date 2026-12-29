package com.lukeneedham.bar.apps

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.hiddenAppsDataStore by preferencesDataStore(name = "hidden_apps")

class DataStoreHiddenAppsRepository(private val context: Context) : HiddenAppsRepository {

    override val hidden: Flow<Set<String>> = context.hiddenAppsDataStore.data.map { it[hiddenKey].orEmpty() }

    override suspend fun setHidden(packageName: String, isHidden: Boolean) {
        context.hiddenAppsDataStore.edit { preferences ->
            val saved = preferences[hiddenKey].orEmpty()
            preferences[hiddenKey] = if (isHidden) saved + packageName else saved - packageName
        }
    }

    private companion object {
        val hiddenKey = stringSetPreferencesKey("hidden")
    }
}
