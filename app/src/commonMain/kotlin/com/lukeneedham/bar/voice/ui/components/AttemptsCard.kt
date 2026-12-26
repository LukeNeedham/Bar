package com.lukeneedham.bar.voice.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_attempt_accepted
import com.lukeneedham.bar.generated.resources.voice_test_attempt_rejected
import com.lukeneedham.bar.generated.resources.voice_test_attempts_none
import com.lukeneedham.bar.generated.resources.voice_test_attempts_title
import com.lukeneedham.bar.generated.resources.voice_test_phrase
import com.lukeneedham.bar.generated.resources.voice_test_slot_cleaned
import com.lukeneedham.bar.generated.resources.voice_test_slot_raw
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.bike.CommandAction
import com.lukeneedham.bar.voice.bike.IntentAttempt
import com.lukeneedham.bar.voice.bike.VoiceCommand
import com.lukeneedham.bar.voice.ui.titleResource
import org.jetbrains.compose.resources.stringResource

/** The phrases that were tried against the text, and whether each one fitted. */
@Composable
internal fun AttemptsCard(attempts: List<IntentAttempt>, modifier: Modifier = Modifier) {
    val rows = attempts.flatMap { attempt -> attemptRows(attempt) }
    TestSectionCard(
        title = stringResource(Res.string.voice_test_attempts_title),
        rows = rows.ifEmpty { listOf(TestRow(label = null, value = stringResource(Res.string.voice_test_attempts_none))) },
        modifier = modifier,
    )
}

@Composable
private fun attemptRows(attempt: IntentAttempt): List<TestRow> {
    val rows = mutableListOf(
        TestRow(
            stringResource(Res.string.voice_test_phrase, stringResource(attempt.action.titleResource())),
            attempt.phrase,
        ),
    )
    if (attempt.rawSlot != null) rows += TestRow(stringResource(Res.string.voice_test_slot_raw), attempt.rawSlot)
    if (attempt.slot != null && attempt.slot != attempt.rawSlot) rows += TestRow(stringResource(Res.string.voice_test_slot_cleaned), attempt.slot)
    rows += TestRow(
        label = null,
        value = stringResource(if (attempt.command != null) Res.string.voice_test_attempt_accepted else Res.string.voice_test_attempt_rejected),
    )
    return rows
}

@Preview
@Composable
private fun Preview() {
    val query = "dog days are over by florence and the machine"
    AppTheme {
        AttemptsCard(listOf(IntentAttempt(CommandAction.playSong, "play {query}", query, query, VoiceCommand.PlaySong(query))))
    }
}

@Preview
@Composable
private fun PreviewRejected() {
    AppTheme {
        AttemptsCard(listOf(IntentAttempt(CommandAction.playSong, "play {query}", "the capital", "capital", null)))
    }
}

@Preview
@Composable
private fun PreviewNone() {
    AppTheme { AttemptsCard(emptyList()) }
}
