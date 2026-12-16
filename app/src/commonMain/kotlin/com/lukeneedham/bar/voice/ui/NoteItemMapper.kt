package com.lukeneedham.bar.voice.ui

import com.lukeneedham.bar.voice.notes.Note
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime

/** Turns a [Note] into what the page shows, with the time in the time zone of the phone, like `2026-12-15 14:05`. */
object NoteItemMapper {

    @OptIn(ExperimentalTime::class)
    fun toItem(note: Note): NoteItem {
        val time = Instant.fromEpochMilliseconds(note.createdAtMs).toLocalDateTime(TimeZone.currentSystemDefault())
        val created = "${time.year}-${pad(time.monthNumber)}-${pad(time.dayOfMonth)} ${pad(time.hour)}:${pad(time.minute)}"
        return NoteItem(id = note.id, text = note.text, createdText = created)
    }

    private fun pad(value: Int) = value.toString().padStart(2, '0')
}
