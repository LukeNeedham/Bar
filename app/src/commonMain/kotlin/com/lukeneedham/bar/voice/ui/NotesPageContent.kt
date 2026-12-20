package com.lukeneedham.bar.voice.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.notes_back
import com.lukeneedham.bar.generated.resources.notes_copied
import com.lukeneedham.bar.generated.resources.notes_copy
import com.lukeneedham.bar.generated.resources.notes_delete
import com.lukeneedham.bar.generated.resources.notes_empty
import com.lukeneedham.bar.generated.resources.notes_help
import com.lukeneedham.bar.generated.resources.notes_title
import com.lukeneedham.bar.voice.ui.components.AppButton
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** All of the page's UI: the notes the rider dictated, each with a button to copy it and one to delete it. */
@Composable
internal fun NotesPageContent(
    state: NotesUiState,
    onBack: () -> Unit,
    onCopy: (Long) -> Unit,
    onDelete: (Long) -> Unit,
) {
    val theme = AppTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.colors.background)
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BasicText(
            text = stringResource(Res.string.notes_title),
            style = TextStyle(
                color = theme.colors.text,
                fontFamily = theme.typefaces.body,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )
        BasicText(
            text = stringResource(if (state.notes.isEmpty()) Res.string.notes_empty else Res.string.notes_help),
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(state.notes, key = { it.id }) { note ->
                NoteCard(
                    note = note,
                    isCopied = note.id == state.copiedId,
                    onCopy = { onCopy(note.id) },
                    onDelete = { onDelete(note.id) },
                )
            }
        }
        AppButton(text = stringResource(Res.string.notes_back), onClick = onBack)
    }
}

@Composable
private fun NoteCard(note: NoteItem, isCopied: Boolean, onCopy: () -> Unit, onDelete: () -> Unit) {
    val theme = AppTheme.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.colors.card.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        BasicText(
            text = note.createdText,
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        SelectionContainer {
            BasicText(
                text = note.text,
                style = TextStyle(color = theme.colors.card.text, fontFamily = theme.typefaces.body, fontSize = 16.sp, lineHeight = 22.sp),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppButton(
                text = stringResource(if (isCopied) Res.string.notes_copied else Res.string.notes_copy),
                onClick = onCopy,
            )
            AppButton(text = stringResource(Res.string.notes_delete), onClick = onDelete)
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        NotesPageContent(
            state = NotesUiState(
                notes = listOf(
                    NoteItem(2, "Buy a new inner tube for the front wheel", "2026-12-15 14:05"),
                    NoteItem(1, "Ask Judith about Saturday's ride", "2026-12-14 09:30"),
                ),
                copiedId = 2,
            ),
            onBack = {},
            onCopy = {},
            onDelete = {},
        )
    }
}

@Preview
@Composable
private fun PreviewEmpty() {
    AppTheme { NotesPageContent(state = NotesUiState(), onBack = {}, onCopy = {}, onDelete = {}) }
}
