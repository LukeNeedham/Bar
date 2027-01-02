package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.BikeSettings
import com.lukeneedham.bar.voice.bike.CommandRunner
import com.lukeneedham.bar.voice.bike.CommandStage
import com.lukeneedham.bar.voice.bike.ExecutionOutcome
import com.lukeneedham.bar.voice.bike.IntentParser
import com.lukeneedham.bar.voice.bike.RunReport
import com.lukeneedham.bar.voice.bike.PhraseBuilder
import com.lukeneedham.bar.voice.bike.SpeechHints
import com.lukeneedham.bar.voice.bike.VoiceCommand
import com.lukeneedham.bar.voice.bike.VoiceCommandParameters
import com.lukeneedham.bar.voice.songs.SongRanker
import com.lukeneedham.bar.voice.songs.SongRankingExplainer
import com.lukeneedham.bar.voice.songs.SongRankingReport
import com.lukeneedham.bar.voice.songs.SongSearch
import com.lukeneedham.bar.voice.spotify.RemoteResult
import com.lukeneedham.bar.voice.spotify.SpotifyRemote
import com.lukeneedham.bar.voice.ui.VoiceTestOutcome
import com.lukeneedham.bar.voice.ui.SpotifyProbePhase
import com.lukeneedham.bar.voice.ui.VoiceTestInput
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
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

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
            FakeSpotifyRemote(),
            PhraseBuilder(),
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
            FakeSpotifyRemote(),
            PhraseBuilder(),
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

    private fun TestScope.heardViewModel(runner: FakeRunner, remote: FakeSpotifyRemote = FakeSpotifyRemote()): VoiceTestViewModel {
        val rig = BikeModeTestRig(backgroundScope)
        val models = FakeModels()
        val speech = ExplicitSpeechToText(FakeRecorderForTest(), NoTranscriber, rig.settings, models, OnDevice("what time is it"), backgroundScope)
        val viewModel = VoiceTestViewModel(
            speech, IntentParser(), VoiceCommandParameters(), SongRankingExplainer(rig.music, SongRanker()), models,
            SpeechHints(rig.settings, BikeModeTestRig.FakeNicknames(), backgroundScope), runner,
            remote,
            PhraseBuilder(),
        )
        settle()
        viewModel.onChoose(viewModel.uiState.value.choices.first { it.isOnDevice })
        settle()
        viewModel.onMicTap()
        settle()
        viewModel.onMicTap()
        settle()
        return viewModel
    }

    private fun TestScope.typingViewModel(runner: FakeRunner): VoiceTestViewModel {
        val rig = BikeModeTestRig(backgroundScope)
        val models = FakeModels()
        val speech = ExplicitSpeechToText(FakeRecorderForTest(), NoTranscriber, rig.settings, models, OnDevice("unused"), backgroundScope)
        val viewModel = VoiceTestViewModel(
            speech, IntentParser(), VoiceCommandParameters(), SongRankingExplainer(rig.music, SongRanker()), models,
            SpeechHints(rig.settings, BikeModeTestRig.FakeNicknames(), backgroundScope), runner,
            FakeSpotifyRemote(),
            PhraseBuilder(),
        )
        settle()
        viewModel.onInputChange(VoiceTestInput.Written)
        return viewModel
    }

    @Test
    fun aTypedCommandIsHandledLikeTheTextOfAListeningWithNoEngineAndNoHints() = runTest {
        val viewModel = typingViewModel(FakeRunner())

        viewModel.onTypedTextChange("  what time is it  ")
        viewModel.onSendTyped()
        settle()

        assertEquals(VoiceTestPhase.Idle, viewModel.uiState.value.phase)
        val heard = viewModel.uiState.value.outcome
        assertIs<VoiceTestOutcome.Heard>(heard)
        assertNull(heard.choice)
        assertNull(heard.model)
        assertEquals("what time is it", heard.trace.transcript)
        assertEquals(emptyList(), viewModel.uiState.value.sentHints)
    }

    @Test
    fun aTypedCommandCanBeCarriedOutAndNarratedLikeASpokenOne() = runTest {
        val runner = FakeRunner()
        val viewModel = typingViewModel(runner)
        viewModel.onTypedTextChange("what time is it")
        viewModel.onSendTyped()
        settle()

        viewModel.onCarryOut()
        settle()
        viewModel.onNarrate("It is five o'clock.")
        settle()

        assertEquals(listOf("what time is it"), runner.transcripts)
        assertEquals(listOf("It is five o'clock."), runner.spoken)
    }

    @Test
    fun anEmptyTypedCommandIsNotSent() = runTest {
        val viewModel = typingViewModel(FakeRunner())

        viewModel.onTypedTextChange("   ")
        viewModel.onSendTyped()
        settle()

        assertEquals(VoiceTestOutcome.None, viewModel.uiState.value.outcome)
    }

    @Test
    fun theInputCanOnlyBeChangedWhileNothingIsRunning() = runTest {
        val runner = FakeRunner().also { it.running = CompletableDeferred() }
        val viewModel = heardViewModel(runner)
        viewModel.onCarryOut()
        settle()
        assertEquals(VoiceTestPhase.Running, viewModel.uiState.value.phase)

        viewModel.onInputChange(VoiceTestInput.Written)

        assertEquals(VoiceTestInput.Voice, viewModel.uiState.value.input)
    }

    @Test
    fun nothingIsCarriedOutOrSpokenUntilAButtonIsTapped() = runTest {
        val runner = FakeRunner()
        val viewModel = heardViewModel(runner)

        assertEquals(emptyList(), runner.transcripts)
        assertEquals(emptyList(), runner.spoken)
        assertNull((viewModel.uiState.value.outcome as VoiceTestOutcome.Heard).run)
    }

    @Test
    fun carryOutRunsTheCommandAndShowsWhatItSaysWithoutSpeakingIt() = runTest {
        val runner = FakeRunner()
        val viewModel = heardViewModel(runner)

        viewModel.onCarryOut()
        settle()

        assertEquals(listOf("what time is it"), runner.transcripts)
        assertEquals(emptyList(), runner.spoken)
        assertEquals(VoiceTestPhase.Idle, viewModel.uiState.value.phase)
        val heard = viewModel.uiState.value.outcome
        assertIs<VoiceTestOutcome.Heard>(heard)
        assertEquals(RunReport.Ran("Fake", emptyList(), listOf("It is five o'clock."), ExecutionOutcome.Done), heard.run)
    }

    @Test
    fun aCommandWithLaterPartsOffersAListeningForEachAndShowsEachInTurn() = runTest {
        val runner = FakeRunner()
        runner.first = RunReport.Ran("AddWishlistItem", emptyList(), listOf("Wishlist item for PoetryBook."), ExecutionOutcome.WishlistNeedsItem, CommandStage.WishlistItem)
        runner.stageReports += RunReport.Ran("WishlistItem", emptyList(), listOf("Added. Start work on it now?"), ExecutionOutcome.Done, CommandStage.WishlistAnswer)
        runner.stageReports += RunReport.Ran("WishlistAnswer", emptyList(), listOf("Opening Claude Code."), ExecutionOutcome.Done)
        val viewModel = heardViewModel(runner)

        viewModel.onCarryOut()
        settle()
        assertEquals(CommandStage.WishlistItem, (viewModel.uiState.value.outcome as VoiceTestOutcome.Heard).nextStage)

        // The button now listens for the words of the item, and the tap that ends it hands them to the stage
        viewModel.onCarryOut()
        settle()
        assertEquals(VoiceTestPhase.Listening, viewModel.uiState.value.phase)
        viewModel.onMicTap()
        settle()
        var heard = viewModel.uiState.value.outcome as VoiceTestOutcome.Heard
        assertEquals(listOf<String?>("what time is it"), runner.stageTranscripts)
        assertEquals(1, heard.stages.size)
        assertEquals("what time is it", heard.stages[0].heard)
        assertEquals(CommandStage.WishlistAnswer, heard.nextStage)
        assertEquals(VoiceTestPhase.Idle, viewModel.uiState.value.phase)

        viewModel.onCarryOut()
        settle()
        viewModel.onMicTap()
        settle()
        heard = viewModel.uiState.value.outcome as VoiceTestOutcome.Heard
        assertEquals(2, heard.stages.size)
        assertNull(heard.nextStage)
        // The command was carried out once: the later buttons only run the stages
        assertEquals(1, runner.transcripts.size)
    }

    @Test
    fun theListeningForALaterPartSendsNoHints() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val runner = FakeRunner()
        runner.first = RunReport.Ran("AddWishlistItem", emptyList(), emptyList(), ExecutionOutcome.WishlistNeedsItem, CommandStage.WishlistItem)
        runner.stageReports += RunReport.Ran("WishlistItem", emptyList(), emptyList(), ExecutionOutcome.Done)
        val models = FakeModels()
        val onDevice = OnDevice("what time is it")
        val speech = ExplicitSpeechToText(FakeRecorderForTest(), NoTranscriber, rig.settings, models, onDevice, backgroundScope)
        val viewModel = VoiceTestViewModel(
            speech, IntentParser(), VoiceCommandParameters(), SongRankingExplainer(rig.music, SongRanker()), models,
            SpeechHints(rig.settings, BikeModeTestRig.FakeNicknames(), backgroundScope), runner,
            FakeSpotifyRemote(),
            PhraseBuilder(),
        )
        settle()
        viewModel.onChoose(viewModel.uiState.value.choices.first { it.isOnDevice })
        settle()
        viewModel.onMicTap()
        settle()
        viewModel.onMicTap()
        settle()
        viewModel.onCarryOut()
        settle()

        viewModel.onCarryOut()
        settle()

        assertEquals("Genie", onDevice.startedWith.first().first())
        assertEquals(emptyList(), onDevice.startedWith.last())
    }

    @Test
    fun aNewListeningDropsTheStageThatWaits() = runTest {
        val runner = FakeRunner()
        runner.first = RunReport.Ran("AddWishlistItem", emptyList(), emptyList(), ExecutionOutcome.WishlistNeedsItem, CommandStage.WishlistItem)
        val viewModel = heardViewModel(runner)
        viewModel.onCarryOut()
        settle()
        val before = runner.drops

        viewModel.onMicTap()
        settle()

        assertEquals(before + 1, runner.drops)
        assertEquals(VoiceTestOutcome.None, viewModel.uiState.value.outcome)
    }

    @Test
    fun narrateSaysALineOfTheCarriedOutCommandAsOftenAsItIsTapped() = runTest {
        val runner = FakeRunner()
        val viewModel = heardViewModel(runner)
        viewModel.onCarryOut()
        settle()

        viewModel.onNarrate("It is five o'clock.")
        settle()
        viewModel.onNarrate("It is five o'clock.")
        settle()

        assertEquals(listOf("It is five o'clock.", "It is five o'clock."), runner.spoken)
        assertEquals(1, runner.transcripts.size)
        assertEquals(VoiceTestPhase.Idle, viewModel.uiState.value.phase)
    }

    @Test
    fun theStopButtonCutsOffAnAnswerThatIsBeingSpoken() = runTest {
        val runner = FakeRunner()
        val viewModel = heardViewModel(runner)
        viewModel.onCarryOut()
        settle()
        runner.speaking = CompletableDeferred()
        viewModel.onNarrate("It is five o'clock.")
        settle()
        assertEquals(VoiceTestPhase.Speaking, viewModel.uiState.value.phase)

        viewModel.onMicTap()
        settle()

        assertEquals(VoiceTestPhase.Idle, viewModel.uiState.value.phase)
        assertEquals(1, runner.stops)
    }

    @Test
    fun theStopButtonCutsOffACommandThatIsRunning() = runTest {
        val runner = FakeRunner().also { it.running = CompletableDeferred() }
        val viewModel = heardViewModel(runner)
        viewModel.onCarryOut()
        settle()
        assertEquals(VoiceTestPhase.Running, viewModel.uiState.value.phase)

        viewModel.onMicTap()
        settle()

        assertEquals(VoiceTestPhase.Idle, viewModel.uiState.value.phase)
        assertEquals(1, runner.stops)
    }

    @Test
    fun theProbePlaysTheFixedTrackNowAndShowsTheExactResult() = runTest {
        val remote = FakeSpotifyRemote()
        val viewModel = heardViewModel(FakeRunner(), remote)

        viewModel.onProbePlayNow()
        settle()

        assertEquals(listOf("spotify:track:4cOdK2wGLETKBW3PvgPWqT"), remote.played)
        assertEquals(SpotifyProbePhase.Idle, viewModel.uiState.value.spotifyProbe.phase)
        assertEquals(RemoteResult.Played(120, true), viewModel.uiState.value.spotifyProbe.result)
    }

    @Test
    fun theProbeCanShowAFailureWithItsClassAndMessage() = runTest {
        val remote = FakeSpotifyRemote().also { it.answer = RemoteResult.Failed("connect", "UserNotAuthorizedException", "Not authorized") }
        val viewModel = heardViewModel(FakeRunner(), remote)

        viewModel.onProbePlayNow()
        settle()

        assertEquals(RemoteResult.Failed("connect", "UserNotAuthorizedException", "Not authorized"), viewModel.uiState.value.spotifyProbe.result)
    }

    @Test
    fun theProbeCountsDownTenSecondsBeforeItPlays() = runTest {
        val remote = FakeSpotifyRemote()
        val viewModel = heardViewModel(FakeRunner(), remote)

        viewModel.onProbePlayLater()
        runCurrent()
        assertEquals(SpotifyProbePhase.Waiting, viewModel.uiState.value.spotifyProbe.phase)
        assertEquals(10, viewModel.uiState.value.spotifyProbe.secondsLeft)
        assertEquals(emptyList(), remote.played)

        settle()

        assertEquals(1, remote.played.size)
        assertEquals(SpotifyProbePhase.Idle, viewModel.uiState.value.spotifyProbe.phase)
    }

    private class FakeSpotifyRemote : SpotifyRemote {
        val played = mutableListOf<String>()
        var answer: RemoteResult = RemoteResult.Played(120, true)

        override suspend fun connect(): RemoteResult = RemoteResult.Connected(120)

        override suspend fun play(uri: String): RemoteResult {
            played += uri
            return answer
        }
    }

    private class FakeRunner : CommandRunner {
        val transcripts = mutableListOf<String>()
        val spoken = mutableListOf<String>()
        var stops = 0

        /** While set, the command does not end until it is completed. */
        var running: CompletableDeferred<Unit>? = null

        /** While set, what is being said does not end until it is completed. */
        var speaking: CompletableDeferred<Unit>? = null

        /** What carrying out answers with. */
        var first: RunReport = RunReport.Ran("Fake", emptyList(), listOf("It is five o'clock."), ExecutionOutcome.Done)

        /** What each stage that follows answers with, in order, and the words that were heard for the stages so far. */
        val stageReports = ArrayDeque<RunReport>()
        val stageTranscripts = mutableListOf<String?>()
        var drops = 0

        override suspend fun carryOut(command: VoiceCommand?, transcript: String): RunReport {
            transcripts += transcript
            running?.await()
            return first
        }

        override suspend fun carryOutStage(transcript: String?): RunReport {
            stageTranscripts += transcript
            return stageReports.removeFirst()
        }

        override fun dropStage() {
            drops++
        }

        override suspend fun speak(lines: List<String>) {
            speaking?.await()
            spoken += lines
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

    @Test
    fun aCommandIsBuiltFromWhatTheBookOffersAndSentWhenItIsWhole() = runTest {
        val viewModel = typingViewModel(FakeRunner())
        viewModel.onInputChange(VoiceTestInput.Constructed)
        assertTrue("play" in viewModel.uiState.value.builder.step.words)

        viewModel.onBuilderWord("play")
        viewModel.onBuilderWord("artist")
        // A word that the book does not offer here is ignored
        viewModel.onBuilderWord("pause")
        assertEquals("play artist", viewModel.uiState.value.typedText)
        assertEquals(listOf("query"), viewModel.uiState.value.builder.step.slots)

        // Not a whole command yet: nothing is sent
        viewModel.onSendTyped()
        settle()
        assertEquals(VoiceTestOutcome.None, viewModel.uiState.value.outcome)

        viewModel.onBuilderSlotTextChange("  Daft Punk ")
        viewModel.onBuilderAddSlot("query")
        settle()
        assertEquals("play artist Daft Punk", viewModel.uiState.value.typedText)
        assertTrue(viewModel.uiState.value.builder.step.canFinish)
        assertEquals("", viewModel.uiState.value.builder.slotText)

        viewModel.onSendTyped()
        settle()
        val heard = viewModel.uiState.value.outcome
        assertIs<VoiceTestOutcome.Heard>(heard)
        assertEquals("play artist Daft Punk", heard.trace.transcript)
    }

    @Test
    fun tappingAnAddedWordTakesItAndWhatCameAfterItOut() = runTest {
        val viewModel = typingViewModel(FakeRunner())
        viewModel.onInputChange(VoiceTestInput.Constructed)
        viewModel.onBuilderWord("play")
        viewModel.onBuilderWord("album")
        viewModel.onBuilderRemove(0)
        assertEquals(emptyList(), viewModel.uiState.value.builder.tokens)
        assertEquals("", viewModel.uiState.value.typedText)
        assertTrue("play" in viewModel.uiState.value.builder.step.words)
    }
}
