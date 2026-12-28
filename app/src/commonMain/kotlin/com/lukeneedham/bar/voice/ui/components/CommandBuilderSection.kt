package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_builder_add
import com.lukeneedham.bar.generated.resources.voice_test_builder_built
import com.lukeneedham.bar.generated.resources.voice_test_builder_empty
import com.lukeneedham.bar.generated.resources.voice_test_builder_fill
import com.lukeneedham.bar.generated.resources.voice_test_builder_hint
import com.lukeneedham.bar.generated.resources.voice_test_builder_next
import com.lukeneedham.bar.generated.resources.voice_test_builder_not_whole
import com.lukeneedham.bar.generated.resources.voice_test_typed_send
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.bike.BuilderStep
import com.lukeneedham.bar.voice.bike.BuilderToken
import com.lukeneedham.bar.voice.ui.CommandBuilderActions
import com.lukeneedham.bar.voice.ui.CommandBuilderUiState
import org.jetbrains.compose.resources.stringResource

/**
 * Constructed input: builds the command word by word from the phrases of the command book. The words that can come next, and the free parts
 * to fill in, are whatever the book allows after what was added (see `PhraseBuilder`): nothing here lists a command.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CommandBuilderSection(
    state: CommandBuilderUiState,
    actions: CommandBuilderActions,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        HintText(stringResource(Res.string.voice_test_builder_hint))
        StatusText(stringResource(Res.string.voice_test_builder_built))
        if (state.tokens.isEmpty()) {
            HintText(stringResource(Res.string.voice_test_builder_empty))
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.tokens.forEachIndexed { index, token ->
                    BuilderChip(text = token.text, isAdded = true, onClick = { actions.onRemove(index) })
                }
            }
        }
        if (state.step.words.isNotEmpty()) {
            StatusText(stringResource(Res.string.voice_test_builder_next))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.step.words.forEach { word ->
                    BuilderChip(text = word, isAdded = false, onClick = { actions.onWord(word) })
                }
            }
        }
        state.step.slots.forEach { slot ->
            AppTextField(label = stringResource(Res.string.voice_test_builder_fill, slot), value = state.slotText, onValueChange = actions.onSlotTextChange)
            AppButton(text = stringResource(Res.string.voice_test_builder_add), onClick = { actions.onAddSlot(slot) })
        }
        if (state.step.canFinish) {
            AppButton(text = stringResource(Res.string.voice_test_typed_send), onClick = onSend)
        } else if (state.tokens.isNotEmpty()) {
            HintText(stringResource(Res.string.voice_test_builder_not_whole))
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        CommandBuilderSection(
            state = CommandBuilderUiState(step = BuilderStep(words = listOf("play", "pause", "send", "record", "open", "navigate", "set"))),
            actions = CommandBuilderActions(),
            onSend = {},
        )
    }
}

@Preview
@Composable
private fun PreviewPlay() {
    AppTheme {
        CommandBuilderSection(
            state = CommandBuilderUiState(
                tokens = listOf(BuilderToken.Word("play")),
                step = BuilderStep(words = listOf("the", "artist", "album", "song", "anything"), slots = listOf("query")),
            ),
            actions = CommandBuilderActions(),
            onSend = {},
        )
    }
}

@Preview
@Composable
private fun PreviewComplete() {
    AppTheme {
        CommandBuilderSection(
            state = CommandBuilderUiState(
                tokens = listOf(BuilderToken.Word("play"), BuilderToken.Word("artist"), BuilderToken.Slot("query", "Daft Punk")),
                step = BuilderStep(canFinish = true),
            ),
            actions = CommandBuilderActions(),
            onSend = {},
        )
    }
}
