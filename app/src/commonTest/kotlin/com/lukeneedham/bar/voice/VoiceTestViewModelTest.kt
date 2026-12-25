package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.BikeSettings
import com.lukeneedham.bar.voice.bike.CommandRunner
import com.lukeneedham.bar.voice.bike.IntentParser
import com.lukeneedham.bar.voice.bike.RunReport
import com.lukeneedham.bar.voice.bike.SpeechHints
import com.lukeneedham.bar.voice.bike.VoiceCommand
import com.lukeneedham.bar.voice.bike.VoiceCommandParameters
import com.lukeneedham.bar.voice.songs.SongRanker
import com.lukeneedham.bar.voice.songs.SongRankingExplainer
import com.lukeneedham.bar.voice.songs.SongRankingReport
import com.lukeneedham.bar.voice.songs.SongSearch
import com.lukeneedham.bar.voice.ui.VoiceTestOutcome
import com.lukeneedham.bar.voice.ui.VoiceTestPhase
import com.lukeneedham.bar.voice.ui.VoiceTestViewModel
import com.lukeneedham.bar.voice.whisper.ExplicitSpeechToText
import com.lukeneedham.bar.voice.whisper.ReportingSpeechToText
import com.lukeneedham.bar.voice.whisper.TranscribeResult
import com.lukeneedham.bar.voice.whisper.Transcriber
import com.lukeneedham.bar.voice.whisper.WhisperEndpoint
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class VoiceTestViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private class OnDevice(private val text: String) : ReportingSpeechToText {
        val startedWith = mutableListOf<List<String>>()
        private var result = CompletableDeferred<String?>()
        override val lastFailure: String? = null
        override fun start(hints: List<String>) {
            startedWith += hints
            result = CompletableDeferred()
        }

        override suspend fun awaitResult(): String? = result.await()
        override fun stopListening() {
            result.complete(text)
        }

        override fun cancel() {
            result.complete(null)
        }
    }

    private object NoTranscriber : Transcriber {
        override suspend fun transcribe(wav: ByteArray, endpoint: WhisperEndpoint, hints: List<String>, timeoutMs: Long) = TranscribeResult.Empty
    }

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun aFailedSpotifySearchCanBeSentAgainAndTheNewAnswerReplacesIt() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val runner = FakeRunner()
        rig.music.searchAnswer = SongSearch.Failed("Timed out after 10 s while getting the access token")
        val models = FakeModels()
        val onDevice = OnDevice("play daft punk")
        val speech = ExplicitSpeechToText(FakeRecorderForTest(), NoTranscriber, rig.settings, models, onDevice, backgroundScope)
        val viewModel = VoiceTestViewModel(
            speech, IntentParser(), VoiceCommandParameters(), SongRankingExplainer(rig.music, SongRanker()), models,
            SpeechHints(rig.settings, BikeModeTestRig.FakeNicknames(), backgroundScope), runner,
        )
        settle()
        viewModel.onChoose(viewModel.uiState.value.choices.first { it.isOnDevice })
        settle()

        viewModel.onMicTap()
        settle()
        viewModel.onMicTap()
        settle()

        val first = viewModel.uiState.value
        assertEquals(VoiceTestPhase.Idle, first.phase)
        val failed = first.outcome
        assertIs<VoiceTestOutcome.Heard>(failed)
        assertIs<SongRankingReport.Failed>(failed.ranking)

        rig.music.searchAnswer = null
        viewModel.onRetryRanking()
        settle()

        val second = viewModel.uiState.value
        assertFalse(second.isRetryingRanking)
        val retried = second.outcome
        assertIs<VoiceTestOutcome.Heard>(retried)
        assertIs<SongRankingReport.Found>(retried.ranking)
        assertEquals(failed.trace, retried.trace)
        assertEquals(listOf("search daft punk", "search daft punk"), rig.music.calls)
    }

    @Test
    fun theHintsAreSentAndShownUnlessTheSwitchIsOff() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val runner = FakeRunner()
        val models = FakeModels()
        val onDevice = OnDevice("play daft punk")
        val speech = ExplicitSpeechToText(FakeRecorderForTest(), NoTranscriber, rig.settings, models, onDevice, backgroundScope)
        val viewModel = VoiceTestViewModel(
            speech, IntentParser(), VoiceCommandParameters(), SongRankingExplainer(rig.music, SongRanker()), models,
            SpeechHints(rig.settings, BikeModeTestRig.FakeNicknames(), backgroundScope), runner,
        )
        settle()
        viewModel.onChoose(viewModel.uiState.value.choices.first { it.isOnDevice })
        settle()

        viewModel.onMicTap()
        settle()
        assertEquals("Genie", onDevice.startedWith.single().first())
        assertEquals(onDevice.startedWith.single(), viewModel.uiState.value.sentHints)
        viewModel.onMicTap()
        settle()

        viewModel.onUseHints(false)
        viewModel.onMicTap()
        settle()
        assertEquals(emptyList(), onDevice.startedWith.last())
        assertEquals(emptyList(), viewModel.uiState.value.sentHints)
    }

    @Test
    fun nothingIsCarriedOutUnlessTheSwitchIsOn() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val runner = FakeRunner()
        val models = FakeModels()
        val speech = ExplicitSpeechToText(FakeRecorderForTest(), NoTranscriber, rig.settings, models, OnDevice("what time is it"), backgroundScope)
        val viewModel = VoiceTestViewModel(
            speech, IntentParser(), VoiceCommandParameters(), SongRankingExplainer(rig.music, SongRanker()), models,
            SpeechHints(rig.settings, BikeModeTestRig.FakeNicknames(), backgroundScope), runner,
        )
        settle()
        viewModel.onChoose(viewModel.uiState.value.choices.first { it.isOnDevice })
        settle()

        viewModel.onMicTap()
        settle()
        viewModel.onMicTap()
        settle()

        assertEquals(emptyList(), runner.transcripts)
        assertNull((viewModel.uiState.value.outcome as VoiceTestOutcome.Heard).run)
    }

    @Test
    fun withTheSwitchOnTheCommandIsCarriedOutAndTheReportShown() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val runner = FakeRunner()
        val models = FakeModels()
        val speech = ExplicitSpeechToText(FakeRecorderForTest(), NoTranscriber, rig.settings, models, OnDevice("what time is it"), backgroundScope)
        val viewModel = VoiceTestViewModel(
            speech, IntentParser(), VoiceCommandParameters(), SongRankingExplainer(rig.music, SongRanker()), models,
            SpeechHints(rig.settings, BikeModeTestRig.FakeNicknames(), backgroundScope), runner,
        )
        settle()
        viewModel.onChoose(viewModel.uiState.value.choices.first { it.isOnDevice })
        viewModel.onRunCommand(true)
        settle()

        viewModel.onMicTap()
        settle()
        viewModel.onMicTap()
        settle()

        assertEquals(listOf("what time is it"), runner.transcripts)
        assertEquals(VoiceTestPhase.Idle, viewModel.uiState.value.phase)
        val heard = viewModel.uiState.value.outcome
        assertIs<VoiceTestOutcome.Heard>(heard)
        assertEquals(RunReport.Ran("Fake", emptyList()), heard.run)
    }

    @Test
    fun theMicButtonCutsOffACommandThatIsRunning() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val runner = FakeRunner().also { it.running = CompletableDeferred() }
        val models = FakeModels()
        val speech = ExplicitSpeechToText(FakeRecorderForTest(), NoTranscriber, rig.settings, models, OnDevice("what time is it"), backgroundScope)
        val viewModel = VoiceTestViewModel(
            speech, IntentParser(), VoiceCommandParameters(), SongRankingExplainer(rig.music, SongRanker()), models,
            SpeechHints(rig.settings, BikeModeTestRig.FakeNicknames(), backgroundScope), runner,
        )
        settle()
        viewModel.onChoose(viewModel.uiState.value.choices.first { it.isOnDevice })
        viewModel.onRunCommand(true)
        settle()
        viewModel.onMicTap()
        settle()
        viewModel.onMicTap()
        settle()
        assertEquals(VoiceTestPhase.Running, viewModel.uiState.value.phase)

        viewModel.onMicTap()
        settle()

        assertEquals(VoiceTestPhase.Idle, viewModel.uiState.value.phase)
        assertEquals(1, runner.stops)
    }

    private class FakeRunner : CommandRunner {
        val transcripts = mutableListOf<String>()
        var stops = 0

        /** While set, the command does not end until it is completed: it is still being said. */
        var running: CompletableDeferred<Unit>? = null
        override suspend fun run(command: VoiceCommand?, transcript: String): RunReport {
            transcripts += transcript
            running?.await()
            return RunReport.Ran("Fake", emptyList())
        }

        override fun stop() {
            stops++
        }
    }

    private fun runTest(block: suspend TestScope.() -> Unit) = kotlinx.coroutines.test.runTest(dispatcher, testBody = block)

    private class FakeRecorderForTest : com.lukeneedham.bar.voice.whisper.AudioRecorder {
        override fun start(source: com.lukeneedham.bar.voice.whisper.MicSource) = Unit
        override fun stop(): ByteArray? = null
        override fun cancel() = Unit
    }
}
