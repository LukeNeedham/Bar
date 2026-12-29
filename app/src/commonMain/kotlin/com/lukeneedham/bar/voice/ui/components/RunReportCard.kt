package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_run_command
import com.lukeneedham.bar.generated.resources.voice_test_run_failed
import com.lukeneedham.bar.generated.resources.voice_test_run_not_run
import com.lukeneedham.bar.generated.resources.voice_test_run_result
import com.lukeneedham.bar.generated.resources.voice_test_run_title
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.generated.resources.voice_test_outcome_app_not_found
import com.lukeneedham.bar.generated.resources.voice_test_outcome_asked
import com.lukeneedham.bar.generated.resources.voice_test_outcome_clock_failed
import com.lukeneedham.bar.generated.resources.voice_test_outcome_done
import com.lukeneedham.bar.generated.resources.voice_test_outcome_navigation_failed
import com.lukeneedham.bar.generated.resources.voice_test_outcome_call_failed
import com.lukeneedham.bar.generated.resources.voice_test_outcome_chat_failed
import com.lukeneedham.bar.generated.resources.voice_test_outcome_no_chat
import com.lukeneedham.bar.generated.resources.voice_test_outcome_note_failed
import com.lukeneedham.bar.generated.resources.voice_test_outcome_play_failed
import com.lukeneedham.bar.generated.resources.voice_test_outcome_playing
import com.lukeneedham.bar.generated.resources.voice_test_outcome_spotify
import com.lukeneedham.bar.generated.resources.voice_test_outcome_wishlist_needs_item
import com.lukeneedham.bar.voice.bike.ExecutionOutcome
import com.lukeneedham.bar.voice.bike.RunReport
import org.jetbrains.compose.resources.stringResource

/** What came of carrying out the command: the command it came to (the language model's tool call too) with its parameters, and what actually happened, or why it was not carried out. */
@Composable
internal fun RunReportCard(report: RunReport, modifier: Modifier = Modifier) {
    val rows = when (report) {
        is RunReport.Ran -> listOf(TestRow(stringResource(Res.string.voice_test_run_command), report.commandName)) +
            report.parameters.map { (name, value) -> TestRow(label = name, value = value) } +
            TestRow(stringResource(Res.string.voice_test_run_result), outcomeText(report.outcome))
        is RunReport.NotRun -> listOf(
            TestRow(stringResource(Res.string.voice_test_run_command), report.commandName),
            TestRow(label = null, value = stringResource(Res.string.voice_test_run_not_run)),
        )
        is RunReport.Failed -> listOf(TestRow(stringResource(Res.string.voice_test_run_failed), report.reason))
    }
    TestSectionCard(title = stringResource(Res.string.voice_test_run_title), rows = rows, modifier = modifier)
}

@Composable
private fun outcomeText(outcome: ExecutionOutcome): String = when (outcome) {
    ExecutionOutcome.Done -> stringResource(Res.string.voice_test_outcome_done)
    ExecutionOutcome.PlayingSong -> stringResource(Res.string.voice_test_outcome_playing)
    ExecutionOutcome.AskedWhichSong -> stringResource(Res.string.voice_test_outcome_asked)
    ExecutionOutcome.SpotifyNotConnected -> stringResource(Res.string.voice_test_outcome_spotify)
    is ExecutionOutcome.PlayFailed -> stringResource(Res.string.voice_test_outcome_play_failed, outcome.reason)
    ExecutionOutcome.ClockFailed -> stringResource(Res.string.voice_test_outcome_clock_failed)
    ExecutionOutcome.NavigationFailed -> stringResource(Res.string.voice_test_outcome_navigation_failed)
    ExecutionOutcome.AppNotFound -> stringResource(Res.string.voice_test_outcome_app_not_found)
    ExecutionOutcome.CallFailed -> stringResource(Res.string.voice_test_outcome_call_failed)
    ExecutionOutcome.NoChat -> stringResource(Res.string.voice_test_outcome_no_chat)
    ExecutionOutcome.ChatFailed -> stringResource(Res.string.voice_test_outcome_chat_failed)
    ExecutionOutcome.NoteFailed -> stringResource(Res.string.voice_test_outcome_note_failed)
    ExecutionOutcome.WishlistNeedsItem -> stringResource(Res.string.voice_test_outcome_wishlist_needs_item)
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        RunReportCard(RunReport.Ran("SetTimer", listOf("seconds" to "600"), listOf("Timer set for ten minutes."), ExecutionOutcome.Done), modifier = Modifier.padding(16.dp))
    }
}

@Preview
@Composable
private fun PreviewAnswer() {
    AppTheme {
        RunReportCard(
            RunReport.Ran("Speak", listOf("text" to "The moon is about 384,000 kilometres away."), listOf("The moon is about 384,000 kilometres away."), ExecutionOutcome.Done),
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun PreviewFailedOutcome() {
    AppTheme {
        RunReportCard(RunReport.Ran("PlaySong", listOf("query" to "dog days are over"), listOf("I could not play that. Check that Spotify is open and try again."),
            ExecutionOutcome.PlayFailed("No device to play on: Spotify answered 404 Not Found: Player command failed: No active device found, and the account lists no device (is the Spotify app open?)"),
        ), modifier = Modifier.padding(16.dp))
    }
}

@Preview
@Composable
private fun PreviewPlaying() {
    AppTheme {
        RunReportCard(RunReport.Ran("PlaySong", listOf("query" to "dog days are over"), emptyList(), ExecutionOutcome.PlayingSong), modifier = Modifier.padding(16.dp))
    }
}

@Preview
@Composable
private fun PreviewWishlistAdded() {
    AppTheme {
        RunReportCard(
            RunReport.Ran(
                "AddWishlistItem",
                listOf("app" to "poetry book", "text" to "show the back button in pink"),
                listOf("Added to the PoetryBook wishlist, it is on the repo. Start work on it now?"),
                ExecutionOutcome.Done,
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun PreviewWishlistNeedsItem() {
    AppTheme {
        RunReportCard(
            RunReport.Ran("AddWishlistItem", listOf("app" to "poetry book"), listOf("Wishlist item for PoetryBook. Say what you want, then stop the recording."), ExecutionOutcome.WishlistNeedsItem),
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun PreviewNotRun() {
    AppTheme {
        RunReportCard(RunReport.NotRun("SendSignalVoice"), modifier = Modifier.padding(16.dp))
    }
}

@Preview
@Composable
private fun PreviewFailed() {
    AppTheme {
        RunReportCard(RunReport.Failed("IllegalStateException: no clock app"), modifier = Modifier.padding(16.dp))
    }
}
