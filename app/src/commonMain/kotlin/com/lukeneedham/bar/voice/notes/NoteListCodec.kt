package com.lukeneedham.bar.voice.notes

import com.lukeneedham.common.logger.Logger
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/** Turns the list of notes into the text that is stored, and back. Never throws: text that cannot be read is an empty list. */
object NoteListCodec {
    private val json = Json { ignoreUnknownKeys = true }
    private val serializer = ListSerializer(Note.serializer())

    fun encode(notes: List<Note>): String = json.encodeToString(serializer, notes)

    fun decode(text: String?): List<Note> {
        if (text.isNullOrBlank()) return emptyList()
        return try {
            json.decodeFromString(serializer, text)
        } catch (e: Exception) {
            Logger.e("Could not read the notes", e, tag = "Notes")
            emptyList()
        }
    }
}
