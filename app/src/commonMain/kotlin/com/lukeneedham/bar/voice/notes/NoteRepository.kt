package com.lukeneedham.bar.voice.notes

import kotlinx.coroutines.flow.Flow

/** Where the notes are kept. */
interface NoteRepository {
    /** All notes, the newest first. Emits again whenever one is added or deleted. */
    val notes: Flow<List<Note>>

    suspend fun add(text: String)

    suspend fun delete(id: Long)
}
