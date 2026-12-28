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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_back
import com.lukeneedham.bar.generated.resources.voice_test_intro
import com.lukeneedham.bar.generated.resources.voice_test_nothing_heard
import com.lukeneedham.bar.generated.resources.voice_test_title
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.bike.CommandAction
import com.lukeneedham.bar.voice.bike.CommandStage
import com.lukeneedham.bar.voice.bike.ExecutionOutcome
import com.lukeneedham.bar.voice.bike.IntentAttempt
import com.lukeneedham.bar.voice.bike.IntentResult
import com.lukeneedham.bar.voice.bike.IntentTrace
import com.lukeneedham.bar.voice.bike.RunReport
import com.lukeneedham.bar.voice.bike.VoiceCommand
import com.lukeneedham.bar.voice.songs.SongCandidate
import com.lukeneedham.bar.voice.songs.SongMatch
import com.lukeneedham.bar.voice.songs.SongRanker
import com.lukeneedham.bar.voice.songs.SongRankingReport
import com.lukeneedham.bar.voice.ui.components.AppButton
import com.lukeneedham.bar.voice.ui.components.CommandInputSection
import com.lukeneedham.bar.voice.ui.components.EngineFailedCard
import com.lukeneedham.bar.voice.ui.components.HintText
import com.lukeneedham.bar.voice.ui.components.NarrationCard
import com.lukeneedham.bar.voice.ui.components.PhaseStatus
import com.lukeneedham.bar.voice.ui.components.RunActions
import com.lukeneedham.bar.voice.ui.components.RunReportCard
import com.lukeneedham.bar.voice.ui.components.SentHintsCard
import com.lukeneedham.bar.voice.ui.components.SpotifyProbeSection
import com.lukeneedham.bar.voice.ui.components.StageRunSection
import com.lukeneedham.bar.voice.ui.components.StatusText
import com.lukeneedham.bar.voice.ui.components.TraceSection
import com.lukeneedham.bar.voice.whisper.SpeechChoice
import org.jetbrains.compose.resources.stringResource

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun VoiceTestPageContent(
    state: VoiceTestUiState,
    onInputChange: (VoiceTestInput) -> Unit,
    onTypedTextChange: (String) -> Unit,
    onSendTyped: () -> Unit,
    onChoose: (SpeechChoice) -> Unit,
    onUseHints: (Boolean) -> Unit,
    onCarryOut: () -> Unit,
    onNarrate: (String) -> Unit,
    onMicTap: () -> Unit,
    onRetryRanking: () -> Unit,
    onProbePlayNow: () -> Unit,
    onProbePlayLater: () -> Unit,
    onBack: () -> Unit,
    builderActions: CommandBuilderActions = CommandBuilderActions(),
) {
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
            style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold),
        )
        HintText(stringResource(Res.string.voice_test_intro))
        CommandInputSection(
            input = state.input,
            typedText = state.typedText,
            choices = state.choices,
            choice = state.choice,
            model = state.model,
            useHints = state.useHints,
            phase = state.phase,
            onInputChange = onInputChange,
            onTypedTextChange = onTypedTextChange,
            onSendTyped = onSendTyped,
            builder = state.builder,
            builderActions = builderActions,
            onChoose = onChoose,
            onUseHints = onUseHints,
            onMicTap = onMicTap,
        )
        // The hints are only sent to a speech engine: a typed command has none
        if (state.input == VoiceTestInput.Voice && (state.phase != VoiceTestPhase.Idle || state.outcome != VoiceTestOutcome.None)) {
            SentHintsCard(sentHints = state.sentHints)
        }
        PhaseStatus(phase = state.phase)
        when (val outcome = state.outcome) {
            VoiceTestOutcome.None -> Unit
            is VoiceTestOutcome.NothingHeard -> StatusText(stringResource(Res.string.voice_test_nothing_heard))
            is VoiceTestOutcome.Failed -> EngineFailedCard(outcome)
            is VoiceTestOutcome.Heard -> {
                TraceSection(
                    choice = outcome.choice,
                    model = outcome.model,
                    trace = outcome.trace,
                    parameters = outcome.parameters,
                    ranking = outcome.ranking,
                    isRetryingRanking = state.isRetryingRanking,
                    onRetryRanking = onRetryRanking,
                )
                RunActions(
                    isBusy = state.phase == VoiceTestPhase.Running || state.phase == VoiceTestPhase.Listening,
                    nextStage = outcome.nextStage,
                    onCarryOut = onCarryOut,
                    onStop = onMicTap,
                )
                outcome.run?.let { run ->
                    RunReportCard(run)
                    if (run is RunReport.Ran) {
                        NarrationCard(lines = run.said, isNarrating = state.phase == VoiceTestPhase.Speaking, onNarrate = onNarrate, onStop = onMicTap)
                    }
                }
                outcome.stages.forEach { stage ->
                    StageRunSection(stage = stage, isNarrating = state.phase == VoiceTestPhase.Speaking, onNarrate = onNarrate, onStop = onMicTap)
                }
            }
        }
        SpotifyProbeSection(state = state.spotifyProbe, onPlayNow = onProbePlayNow, onPlayLater = onProbePlayLater)
        AppButton(text = stringResource(Res.string.voice_test_back), onClick = onBack)
    }
}

/** For Android Studio while building the page. */
@Preview
@Composable
private fun Preview() {
    AppTheme {
        VoiceTestPageContent(
            state = VoiceTestUiState(
                outcome = VoiceTestOutcome.Heard(
                    choice = SpeechChoice("groq", "Groq speech", isOnDevice = false),
                    model = "whisper-large-v3-turbo",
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
                        result = IntentResult.Matched(VoiceCommand.PlaySong("dog days are over by florence and the machine")),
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
            onInputChange = {},
            onTypedTextChange = {},
            onSendTyped = {},
            onChoose = {},
            onUseHints = {}, onCarryOut = {}, onNarrate = {},
            onMicTap = {},
            onRetryRanking = {},
            onProbePlayNow = {},
            onProbePlayLater = {},
            onBack = {},
        )
    }
}

@Preview
@Composable
private fun PreviewTyped() {
    val query = "what time is it"
    AppTheme {
        VoiceTestPageContent(
            state = VoiceTestUiState(
                input = VoiceTestInput.Written,
                typedText = query,
                outcome = VoiceTestOutcome.Heard(
                    choice = null,
                    model = null,
                    trace = IntentTrace(query, query, emptyList(), query, emptyList(), IntentResult.NoMatch(query)),
                    parameters = emptyList(),
                ),
            ),
            onInputChange = {}, onTypedTextChange = {}, onSendTyped = {},
            onChoose = {}, onUseHints = {}, onCarryOut = {}, onNarrate = {},
            onMicTap = {},
            onRetryRanking = {},
            onProbePlayNow = {},
            onProbePlayLater = {},
            onBack = {},
        )
    }
}

@Preview
@Composable
private fun PreviewListening() {
    AppTheme {
        VoiceTestPageContent(state = VoiceTestUiState(phase = VoiceTestPhase.Listening), onInputChange = {}, onTypedTextChange = {}, onSendTyped = {}, onChoose = {}, onUseHints = {}, onCarryOut = {}, onNarrate = {}, onMicTap = {}, onRetryRanking = {}, onProbePlayNow = {}, onProbePlayLater = {}, onBack = {})
    }
}

@Preview
@Composable
private fun PreviewFailed() {
    AppTheme {
        VoiceTestPageContent(
            state = VoiceTestUiState(
                choice = SpeechChoice("openai", "OpenAI speech", isOnDevice = false),
                model = "gpt-4o-transcribe",
                outcome = VoiceTestOutcome.Failed(SpeechChoice("openai", "OpenAI speech", isOnDevice = false), "gpt-4o-transcribe", "UnknownHostException: Unable to resolve host \"api.openai.com\""),
            ),
            onInputChange = {},
            onTypedTextChange = {},
            onSendTyped = {},
            onChoose = {},
            onUseHints = {}, onCarryOut = {}, onNarrate = {},
            onMicTap = {},
            onRetryRanking = {},
            onProbePlayNow = {},
            onProbePlayLater = {},
            onBack = {},
        )
    }
}

@Preview
@Composable
private fun PreviewRankingFailed() {
    val query = "dog days are over"
    val command = VoiceCommand.PlaySong(query)
    AppTheme {
        VoiceTestPageContent(
            state = VoiceTestUiState(
                outcome = VoiceTestOutcome.Heard(
                    choice = SpeechChoice("groq", "Groq speech", isOnDevice = false),
                    model = "whisper-large-v3-turbo",
                    trace = IntentTrace(
                        transcript = "play $query",
                        normalized = "play $query",
                        politeRemoved = emptyList(),
                        text = "play $query",
                        attempts = listOf(IntentAttempt(CommandAction.playSong, "play {query}", query, query, command)),
                        result = IntentResult.Matched(command),
                    ),
                    parameters = listOf("query" to query),
                    ranking = SongRankingReport.Failed("Timed out after 10 s while getting the access token"),
                ),
            ),
            onInputChange = {},
            onTypedTextChange = {},
            onSendTyped = {},
            onChoose = {},
            onUseHints = {}, onCarryOut = {}, onNarrate = {},
            onMicTap = {},
            onRetryRanking = {},
            onProbePlayNow = {},
            onProbePlayLater = {},
            onBack = {},
        )
    }
}

@Preview
@Composable
private fun PreviewNoMatch() {
    AppTheme {
        VoiceTestPageContent(
            state = VoiceTestUiState(
                outcome = VoiceTestOutcome.Heard(
                    choice = SpeechChoice("groq", "Groq speech", isOnDevice = false),
                    model = "whisper-large-v3-turbo",
                    trace = IntentTrace(
                        transcript = "What is the capital of France?",
                        normalized = "what is the capital of france",
                        politeRemoved = emptyList(),
                        text = "what is the capital of france",
                        attempts = emptyList(),
                        result = IntentResult.NoMatch("What is the capital of France?"),
                    ),
                    parameters = emptyList(),
                ),
            ),
            onInputChange = {},
            onTypedTextChange = {},
            onSendTyped = {},
            onChoose = {},
            onUseHints = {}, onCarryOut = {}, onNarrate = {},
            onMicTap = {},
            onRetryRanking = {},
            onProbePlayNow = {},
            onProbePlayLater = {},
            onBack = {},
        )
    }
}

@Preview
@Composable
private fun PreviewWishlistStages() {
    val spoken = "new wishlist item for poetry book"
    val command = VoiceCommand.AddWishlistItem("poetry book")
    AppTheme {
        VoiceTestPageContent(
            state = VoiceTestUiState(
                input = VoiceTestInput.Written,
                typedText = spoken,
                outcome = VoiceTestOutcome.Heard(
                    choice = null,
                    model = null,
                    trace = IntentTrace(
                        transcript = spoken,
                        normalized = spoken,
                        politeRemoved = emptyList(),
                        text = spoken,
                        attempts = listOf(IntentAttempt(CommandAction.addWishlistItem, "(new|add|create|make) [a|another] [new] wishlist item (for|to|in|on) [the] {app}", "poetry book", "poetry book", command)),
                        result = IntentResult.Matched(command),
                    ),
                    parameters = listOf("app" to "poetry book"),
                    run = RunReport.Ran(
                        "AddWishlistItem",
                        listOf("app" to "poetry book"),
                        listOf("Wishlist item for PoetryBook. Say what you want, then stop the recording."),
                        ExecutionOutcome.WishlistNeedsItem,
                        CommandStage.WishlistItem,
                    ),
                    stages = listOf(
                        StageRun(
                            heard = "Show the back button in pink",
                            report = RunReport.Ran(
                                "WishlistItem",
                                listOf("heard" to "Show the back button in pink"),
                                listOf("Added to the PoetryBook wishlist, it is on the repo. Start work on it now?"),
                                ExecutionOutcome.Done,
                                CommandStage.WishlistAnswer,
                            ),
                        ),
                    ),
                ),
            ),
            onInputChange = {}, onTypedTextChange = {}, onSendTyped = {},
            onChoose = {}, onUseHints = {}, onCarryOut = {}, onNarrate = {},
            onMicTap = {},
            onRetryRanking = {},
            onProbePlayNow = {},
            onProbePlayLater = {},
            onBack = {},
        )
    }
}
