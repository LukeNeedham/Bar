package com.lukeneedham.bar.contacts

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lukeneedham.bar.voice.bike.ChatApp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

private val Context.contactsDataStore by preferencesDataStore(name = "contacts")

class DataStoreContactRepository(private val context: Context) : ContactRepository {

    override val contacts: Flow<List<SavedContact>> = context.contactsDataStore.data.map { decode(it[contactsKey]) }

    override suspend fun save(contact: SavedContact) = update { saved ->
        if (saved.any { it.key == contact.key }) saved.map { if (it.key == contact.key) contact else it } else saved + contact
    }

    override suspend fun setApp(key: ContactKey, app: ChatApp) = update { saved -> saved.map { if (it.key == key) it.copy(app = app) else it } }

    override suspend fun remove(key: ContactKey) = update { saved -> saved.filterNot { it.key == key } }

    private suspend fun update(change: (List<SavedContact>) -> List<SavedContact>) {
        context.contactsDataStore.edit { preferences ->
            preferences[contactsKey] = json.encodeToString(serializer, change(decode(preferences[contactsKey])))
        }
    }

    /** A text that cannot be read (written by another version) is the empty list, not a crash. */
    private fun decode(text: String?): List<SavedContact> =
        text?.let { runCatching { json.decodeFromString(serializer, it) }.getOrNull() }.orEmpty()

    private companion object {
        val contactsKey = stringPreferencesKey("contacts")
        val serializer = ListSerializer(SavedContact.serializer())
        val json = Json { ignoreUnknownKeys = true }
    }
}
