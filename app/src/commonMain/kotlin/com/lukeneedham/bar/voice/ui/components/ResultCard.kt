package com.lukeneedham.bar.voice.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_result_command
import com.lukeneedham.bar.generated.resources.voice_test_result_no_match
import com.lukeneedham.bar.generated.resources.voice_test_result_no_parameters
import com.lukeneedham.bar.generated.resources.voice_test_result_title
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.bike.CommandAction
import com.lukeneedham.bar.voice.bike.IntentAttempt
import com.lukeneedham.bar.voice.bike.IntentResult
import com.lukeneedham.bar.voice.bike.IntentTrace
import com.lukeneedham.bar.voice.bike.VoiceCommand
import com.lukeneedham.bar.voice.ui.titleResource
import org.jetbrains.compose.resources.stringResource

/** What came out: the command that matched with its parameters, or that none did. */
@Composable
internal fun ResultCard(trace: IntentTrace, parameters: List<Pair<String, String>>, modifier: Modifier = Modifier) {
    val rows = mutableListOf<TestRow>()
    val matched = trace.attempts.lastOrNull { it.command != null }
    if (trace.command == null || matched == null) {
        rows += TestRow(label = null, value = stringResource(Res.string.voice_test_result_no_match))
    } else {
        rows += TestRow(stringResource(Res.string.voice_test_result_command), stringResource(matched.action.titleResource()))
    }
    rows += parameters.map { (name, value) -> TestRow(label = name, value = value) }
    if (parameters.isEmpty() && matched != null) {
        rows += TestRow(label = null, value = stringResource(Res.string.voice_test_result_no_parameters))
    }
    TestSectionCard(title = stringResource(Res.string.voice_test_result_title), rows = rows, modifier = modifier)
}

@Preview
@Composable
private fun Preview() {
    val query = "dog days are over"
    val command = VoiceCommand.PlaySong(query)
    val trace = IntentTrace(
        transcript = "play $query",
        normalized = "play $query",
        politeRemoved = emptyList(),
        text = "play $query",
        attempts = listOf(IntentAttempt(CommandAction.playSong, "play {query}", query, query, command)),
        result = IntentResult.Matched(command),
    )
    AppTheme { ResultCard(trace = trace, parameters = listOf("query" to query)) }
}

@Preview
@Composable
private fun PreviewNoMatch() {
    val trace = IntentTrace(
        transcript = "What is the capital of France?",
        normalized = "what is the capital of france",
        politeRemoved = emptyList(),
        text = "what is the capital of france",
        attempts = emptyList(),
        result = IntentResult.NoMatch("What is the capital of France?"),
    )
    AppTheme { ResultCard(trace = trace, parameters = emptyList()) }
}
