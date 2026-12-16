package com.lukeneedham.bar.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.voice.bike.CommandAction
import com.lukeneedham.bar.voice.bike.CommandSheetItem
import com.lukeneedham.bar.voice.bike.PhrasePart
import com.lukeneedham.bar.voice.bike.PhrasePartKind
import com.lukeneedham.bar.voice.bike.StepVariant
import com.lukeneedham.bar.voice.ui.CommandsPageContent
import com.lukeneedham.bar.voice.ui.CommandsUiState
import com.lukeneedham.bar.ui.theme.AppTheme

/** Rendered by CI to docs/screenshots/<position in order.txt>-CommandsPage.png. */
@Preview
@Composable
private fun CommandsPageScreenshot() {
    val state = CommandsUiState(
        politeWords = listOf("please"),
        items = listOf(
            CommandSheetItem(
                action = CommandAction.pause,
                phrases = listOf(
                    listOf(
                        PhrasePart("pause / stop", PhrasePartKind.Required),
                        PhrasePart("the", PhrasePartKind.Optional),
                        PhrasePart("music / song / playback", PhrasePartKind.Optional),
                    ),
                ),
                steps = 1,
                variants = emptyList(),
            ),
            CommandSheetItem(
                action = CommandAction.volumeUp,
                phrases = listOf(
                    listOf(
                        PhrasePart("turn", PhrasePartKind.Optional),
                        PhrasePart("the", PhrasePartKind.Optional),
                        PhrasePart("volume", PhrasePartKind.Required),
                        PhrasePart("way", PhrasePartKind.Optional),
                        PhrasePart("up", PhrasePartKind.Required),
                        PhrasePart("a lot", PhrasePartKind.Optional),
                    ),
                ),
                steps = 1,
                variants = listOf(StepVariant(words = listOf("much", "a lot", "way"), steps = 5)),
            ),
            CommandSheetItem(
                action = CommandAction.navigate,
                phrases = listOf(
                    listOf(
                        PhrasePart("navigate / take me / directions / route / cycle / go", PhrasePartKind.Required),
                        PhrasePart("to", PhrasePartKind.Required),
                        PhrasePart("<destination>", PhrasePartKind.Slot),
                    ),
                ),
                steps = 1,
                variants = emptyList(),
            ),
            CommandSheetItem(
                action = CommandAction.playSong,
                phrases = listOf(listOf(PhrasePart("play", PhrasePartKind.Required), PhrasePart("<query>", PhrasePartKind.Slot))),
                steps = 1,
                variants = emptyList(),
            ),
        ),
    )
    AppTheme {
        CommandsPageContent(state = state, onBack = {})
    }
}
