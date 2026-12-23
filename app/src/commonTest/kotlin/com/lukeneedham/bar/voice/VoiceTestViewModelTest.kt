package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.BikeSettings
import com.lukeneedham.bar.voice.bike.IntentParser
import com.lukeneedham.bar.voice.bike.SpeechHints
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
import com.lukeneedham.bar.voice.whisper.SpeechChoice
import com.lukeneedham.bar.voice.whisper.TranscribeResult
import com.lukeneedham.bar.voice.whisper.Transcriber
import com.lukeneedham.bar.voice.whisper.WhisperEndpoint
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs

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
        rig.music.searchAnswer = SongSearch.Failed("Timed out after 10 s while getting the access token")
        val onDevice = OnDevice("play daft punk")
        val speech = ExplicitSpeechToText(FakeRecorderForTest(), NoTranscriber, rig.settings, onDevice, backgroundScope)
        val viewModel = VoiceTestViewModel(
            speech, IntentParser(), VoiceCommandParameters(), SongRankingExplainer(rig.music, SongRanker()), rig.settings,
            SpeechHints(rig.settings, BikeModeTestRig.FakeNicknames(), backgroundScope),
        )
        advanceUntilIdle()
        viewModel.onChoose(SpeechChoice.OnDevice)
        advanceUntilIdle()

        viewModel.onMicTap()
        advanceUntilIdle()
        viewModel.onMicTap()
        advanceUntilIdle()

        val first = viewModel.uiState.value
        assertEquals(VoiceTestPhase.Idle, first.phase)
        val failed = first.outcome
        assertIs<VoiceTestOutcome.Heard>(failed)
        assertIs<SongRankingReport.Failed>(failed.ranking)

        rig.music.searchAnswer = null
        viewModel.onRetryRanking()
        advanceUntilIdle()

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
        val onDevice = OnDevice("play daft punk")
        val speech = ExplicitSpeechToText(FakeRecorderForTest(), NoTranscriber, rig.settings, onDevice, backgroundScope)
        val viewModel = VoiceTestViewModel(
            speech, IntentParser(), VoiceCommandParameters(), SongRankingExplainer(rig.music, SongRanker()), rig.settings,
            SpeechHints(rig.settings, BikeModeTestRig.FakeNicknames(), backgroundScope),
        )
        advanceUntilIdle()
        viewModel.onChoose(SpeechChoice.OnDevice)
        advanceUntilIdle()

        viewModel.onMicTap()
        advanceUntilIdle()
        assertEquals("Genie", onDevice.startedWith.single().first())
        assertEquals(onDevice.startedWith.single(), viewModel.uiState.value.sentHints)
        viewModel.onMicTap()
        advanceUntilIdle()

        viewModel.onUseHints(false)
        viewModel.onMicTap()
        advanceUntilIdle()
        assertEquals(emptyList(), onDevice.startedWith.last())
        assertEquals(emptyList(), viewModel.uiState.value.sentHints)
    }

    private fun runTest(block: suspend TestScope.() -> Unit) = kotlinx.coroutines.test.runTest(dispatcher, testBody = block)

    private class FakeRecorderForTest : com.lukeneedham.bar.voice.whisper.AudioRecorder {
        override fun start(source: com.lukeneedham.bar.voice.whisper.MicSource) = Unit
        override fun stop(): ByteArray? = null
        override fun cancel() = Unit
    }
}
