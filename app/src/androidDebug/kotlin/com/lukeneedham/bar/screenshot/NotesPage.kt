package com.lukeneedham.bar.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.voice.ui.NoteItem
import com.lukeneedham.bar.voice.ui.NotesPageContent
import com.lukeneedham.bar.voice.ui.NotesUiState
import com.lukeneedham.bar.ui.theme.AppTheme

/** Rendered by CI to docs/screenshots/<position in order.txt>-NotesPage.png. */
@Preview
@Composable
private fun NotesPageScreenshot() {
    val state = NotesUiState(
        notes = listOf(
            NoteItem(3, "Buy a new inner tube for the front wheel", "2026-12-15 14:05"),
            NoteItem(2, "Ask Judith about Saturday's ride", "2026-12-14 09:30"),
            NoteItem(1, "Check the rear light battery", "2026-12-12 18:42"),
        ),
        copiedId = 3,
    )
    AppTheme { NotesPageContent(state = state, onBack = {}, onCopy = {}, onDelete = {}) }
}
