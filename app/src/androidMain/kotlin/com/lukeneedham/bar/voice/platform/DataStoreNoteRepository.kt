package com.lukeneedham.bar.voice.platform

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lukeneedham.bar.voice.notes.Note
import com.lukeneedham.bar.voice.notes.NoteListCodec
import com.lukeneedham.bar.voice.notes.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.notesDataStore by preferencesDataStore(name = "notes")

class DataStoreNoteRepository(private val context: Context) : NoteRepository {

    override val notes: Flow<List<Note>> = context.notesDataStore.data.map { NoteListCodec.decode(it[notesKey]) }

    override suspend fun add(text: String) {
        val now = System.currentTimeMillis()
        context.notesDataStore.edit { preferences ->
            val saved = NoteListCodec.decode(preferences[notesKey])
            // The time in milliseconds is the id, moved on by one if two notes are made in the same millisecond
            val id = maxOf(now, (saved.maxOfOrNull { it.id } ?: 0L) + 1)
            preferences[notesKey] = NoteListCodec.encode(listOf(Note(id, text, now)) + saved)
        }
    }

    override suspend fun delete(id: Long) {
        context.notesDataStore.edit { preferences ->
            val saved = NoteListCodec.decode(preferences[notesKey])
            preferences[notesKey] = NoteListCodec.encode(saved.filterNot { it.id == id })
        }
    }

    private companion object {
        val notesKey = stringPreferencesKey("notes")
    }
}
