package com.lukeneedham.bar.voice.ui

/** [copiedId] is the note that was copied last, so that its button can say so. */
data class NotesUiState(
    val notes: List<NoteItem> = emptyList(),
    val copiedId: Long? = null,
)
