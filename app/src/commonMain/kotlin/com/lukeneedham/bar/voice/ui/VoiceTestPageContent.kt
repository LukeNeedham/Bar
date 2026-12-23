package com.lukeneedham.bar.voice.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_attempt_accepted
import com.lukeneedham.bar.generated.resources.voice_test_attempt_rejected
import com.lukeneedham.bar.generated.resources.voice_test_attempts_none
import com.lukeneedham.bar.generated.resources.voice_test_attempts_title
import com.lukeneedham.bar.generated.resources.voice_test_back
import com.lukeneedham.bar.generated.resources.voice_test_cleaned_normalized
import com.lukeneedham.bar.generated.resources.voice_test_cleaned_polite
import com.lukeneedham.bar.generated.resources.voice_test_cleaned_text
import com.lukeneedham.bar.generated.resources.voice_test_cleaned_title
import com.lukeneedham.bar.generated.resources.voice_test_heard_title
import com.lukeneedham.bar.generated.resources.voice_test_intro
import com.lukeneedham.bar.generated.resources.voice_test_mic_start
import com.lukeneedham.bar.generated.resources.voice_test_mic_stop
import com.lukeneedham.bar.generated.resources.voice_test_nothing_heard
import com.lukeneedham.bar.generated.resources.voice_test_phrase
import com.lukeneedham.bar.generated.resources.voice_test_result_command
import com.lukeneedham.bar.generated.resources.voice_test_result_llm
import com.lukeneedham.bar.generated.resources.voice_test_result_no_parameters
import com.lukeneedham.bar.generated.resources.voice_test_result_title
import com.lukeneedham.bar.generated.resources.voice_test_slot_cleaned
import com.lukeneedham.bar.generated.resources.voice_test_slot_raw
import com.lukeneedham.bar.generated.resources.voice_test_status_listening
import com.lukeneedham.bar.generated.resources.voice_test_status_working
import com.lukeneedham.bar.generated.resources.voice_test_title
import com.lukeneedham.bar.generated.resources.voice_test_ranking_artist
import com.lukeneedham.bar.generated.resources.voice_test_ranking_asks
import com.lukeneedham.bar.generated.resources.voice_test_ranking_failed
import com.lukeneedham.bar.generated.resources.voice_test_ranking_none
import com.lukeneedham.bar.generated.resources.voice_test_ranking_not_connected
import com.lukeneedham.bar.generated.resources.voice_test_ranking_plays
import com.lukeneedham.bar.generated.resources.voice_test_ranking_reason
import com.lukeneedham.bar.generated.resources.voice_test_ranking_score
import com.lukeneedham.bar.generated.resources.voice_test_ranking_title
import com.lukeneedham.bar.voice.songs.SongCandidate
import com.lukeneedham.bar.voice.songs.SongMatch
import com.lukeneedham.bar.voice.songs.SongRanker
import com.lukeneedham.bar.voice.songs.SongRankingReport
import kotlin.math.roundToInt
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.bike.CommandAction
import com.lukeneedham.bar.voice.bike.IntentAttempt
import com.lukeneedham.bar.voice.bike.IntentTrace
import com.lukeneedham.bar.voice.bike.VoiceCommand
import com.lukeneedham.bar.voice.ui.components.AppButton
import com.lukeneedham.bar.voice.ui.components.TestRow
import com.lukeneedham.bar.voice.ui.components.TestSectionCard
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun VoiceTestPageContent(state: VoiceTestUiState, onMicTap: () -> Unit, onBack: () -> Unit) {
    val theme = AppTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.colors.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BasicText(
            text = stringResource(Res.string.voice_test_title),
            style = TextStyle(
                color = theme.colors.text,
                fontFamily = theme.typefaces.body,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )
        BasicText(
            text = stringResource(Res.string.voice_test_intro),
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        AppButton(
            text = stringResource(if (state.phase == VoiceTestPhase.Listening) Res.string.voice_test_mic_stop else Res.string.voice_test_mic_start),
            onClick = onMicTap,
        )
        when (state.phase) {
            VoiceTestPhase.Idle -> Unit
            VoiceTestPhase.Listening -> Status(stringResource(Res.string.voice_test_status_listening))
            VoiceTestPhase.Working -> Status(stringResource(Res.string.voice_test_status_working))
        }
        when (val outcome = state.outcome) {
            VoiceTestOutcome.None -> Unit
            VoiceTestOutcome.NothingHeard -> Status(stringResource(Res.string.voice_test_nothing_heard))
            is VoiceTestOutcome.Heard -> Trace(outcome.trace, outcome.parameters, outcome.ranking)
        }
        AppButton(text = stringResource(Res.string.voice_test_back), onClick = onBack)
    }
}

@Composable
private fun Status(text: String) {
    val theme = AppTheme.current
    BasicText(
        text = text,
        style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 15.sp, lineHeight = 20.sp),
    )
}

/** The steps: what was heard, what was cleaned off it, the phrases that fitted, what came out and, for a song, how Spotify's results were ranked. */
@Composable
private fun Trace(trace: IntentTrace, parameters: List<Pair<String, String>>, ranking: SongRankingReport?) {
    TestSectionCard(
        title = stringResource(Res.string.voice_test_heard_title),
        rows = listOf(TestRow(label = null, value = trace.transcript)),
    )
    val cleaned = mutableListOf(TestRow(stringResource(Res.string.voice_test_cleaned_normalized), trace.normalized))
    if (trace.politeRemoved.isNotEmpty()) {
        cleaned += TestRow(stringResource(Res.string.voice_test_cleaned_polite), trace.politeRemoved.joinToString())
    }
    cleaned += TestRow(stringResource(Res.string.voice_test_cleaned_text), trace.text)
    TestSectionCard(title = stringResource(Res.string.voice_test_cleaned_title), rows = cleaned)

    val attempts = trace.attempts.flatMap { attempt -> attemptRows(attempt) }
    TestSectionCard(
        title = stringResource(Res.string.voice_test_attempts_title),
        rows = attempts.ifEmpty { listOf(TestRow(label = null, value = stringResource(Res.string.voice_test_attempts_none))) },
    )

    val result = mutableListOf<TestRow>()
    val matched = trace.attempts.lastOrNull { it.command != null }
    if (trace.command is VoiceCommand.LlmFallback || matched == null) {
        result += TestRow(label = null, value = stringResource(Res.string.voice_test_result_llm))
    } else {
        result += TestRow(stringResource(Res.string.voice_test_result_command), stringResource(matched.action.titleResource()))
    }
    result += parameters.map { (name, value) -> TestRow(label = name, value = value) }
    if (parameters.isEmpty() && matched != null) {
        result += TestRow(label = null, value = stringResource(Res.string.voice_test_result_no_parameters))
    }
    TestSectionCard(title = stringResource(Res.string.voice_test_result_title), rows = result)
    if (ranking != null) TestSectionCard(title = stringResource(Res.string.voice_test_ranking_title), rows = rankingRows(ranking))
}

/** The best results of the search with their scores, and what Bar would do with them. */
@Composable
private fun rankingRows(ranking: SongRankingReport): List<TestRow> = when (ranking) {
    SongRankingReport.NotConnected -> listOf(TestRow(null, stringResource(Res.string.voice_test_ranking_not_connected)))
    is SongRankingReport.Failed -> listOf(
        TestRow(null, stringResource(Res.string.voice_test_ranking_failed)),
        TestRow(stringResource(Res.string.voice_test_ranking_reason), ranking.reason),
    )
    is SongRankingReport.Found -> {
        val rows = ranking.ranked.take(maxRankedShown).map { scored ->
            val name = if (scored.candidate.isArtist) {
                stringResource(Res.string.voice_test_ranking_artist, scored.candidate.title)
            } else {
                scored.candidate.spoken
            }
            TestRow(stringResource(Res.string.voice_test_ranking_score, (scored.score * 100).roundToInt()), name)
        }
        val decision = when (val match = ranking.match) {
            is SongMatch.Confident -> stringResource(Res.string.voice_test_ranking_plays, match.candidate.spoken)
            is SongMatch.Unsure -> stringResource(
                Res.string.voice_test_ranking_asks,
                match.options.getOrNull(0)?.spoken.orEmpty(),
                match.options.getOrNull(1)?.spoken.orEmpty(),
            )
            SongMatch.None -> stringResource(Res.string.voice_test_ranking_none)
        }
        rows + TestRow(null, decision)
    }
}

private const val maxRankedShown = 5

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

/** For Android Studio while building the page. */
@Preview
@Composable
private fun Preview() {
    AppTheme {
        VoiceTestPageContent(
            state = VoiceTestUiState(
                outcome = VoiceTestOutcome.Heard(
                    trace = IntentTrace(
                        transcript = "Please play Dog Days Are Over by Florence and the Machine",
                        normalized = "please play dog days are over by florence and the machine",
                        politeRemoved = listOf("please"),
                        text = "play dog days are over by florence and the machine",
                        attempts = listOf(
                            IntentAttempt(
                                action = CommandAction.playSong,
                                phrase = "play {query}",
                                rawSlot = "dog days are over by florence and the machine",
                                slot = "dog days are over by florence and the machine",
                                command = VoiceCommand.PlaySong("dog days are over by florence and the machine"),
                            ),
                        ),
                        command = VoiceCommand.PlaySong("dog days are over by florence and the machine"),
                    ),
                    parameters = listOf("query" to "dog days are over by florence and the machine"),
                    ranking = SongRankingReport.Found(
                        ranked = listOf(
                            SongRanker.Scored(SongCandidate("spotify:track:1", "Dog Days Are Over", "Florence + The Machine"), 1.0),
                            SongRanker.Scored(SongCandidate("spotify:artist:2", "Florence + The Machine", "", isArtist = true), 0.62),
                        ),
                        match = SongMatch.Confident(SongCandidate("spotify:track:1", "Dog Days Are Over", "Florence + The Machine")),
                    ),
                ),
            ),
            onMicTap = {},
            onBack = {},
        )
    }
}

@Preview
@Composable
private fun PreviewListening() {
    AppTheme {
        VoiceTestPageContent(state = VoiceTestUiState(phase = VoiceTestPhase.Listening), onMicTap = {}, onBack = {})
    }
}
