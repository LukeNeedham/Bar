package com.lukeneedham.bar.voice.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.bar.voice.bike.BuilderToken
import com.lukeneedham.bar.voice.bike.CommandRunner
import com.lukeneedham.bar.voice.bike.IntentParser
import com.lukeneedham.bar.voice.bike.PhraseBuilder
import com.lukeneedham.bar.voice.bike.RunReport
import com.lukeneedham.bar.voice.bike.SpeechHints
import com.lukeneedham.bar.voice.bike.VoiceCommand
import com.lukeneedham.bar.voice.bike.VoiceCommandParameters
import com.lukeneedham.bar.voice.models.ModelRepository
import com.lukeneedham.bar.voice.models.ModelResolver
import com.lukeneedham.bar.voice.songs.SongRankingExplainer
import com.lukeneedham.bar.voice.songs.MusicKind
import com.lukeneedham.bar.voice.songs.SongRankingReport
import com.lukeneedham.bar.voice.spotify.RemoteResult
import com.lukeneedham.bar.voice.spotify.SpotifyRemote
import com.lukeneedham.bar.voice.whisper.ExplicitSpeechResult
import com.lukeneedham.bar.voice.whisper.ExplicitSpeechToText
import com.lukeneedham.bar.voice.whisper.SpeechChoice
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Listens once, with the engine that was picked by hand and no other, and shows how the text was understood. If the engine cannot do it
 * (no key, offline, an error answer) the error is shown: there is no fallback. By default nothing is carried out: no command runs and the
 * language model is not asked, and a song to play is searched and ranked, but not played. A button under the result carries the command out
 * for real (without a sound), and shows what came of it and what it says; each line it says has a button that narrates it with the voice of the app.
 */
class VoiceTestViewModel(
    private val speech: ExplicitSpeechToText,
    private val intentParser: IntentParser,
    private val parameters: VoiceCommandParameters,
    private val rankingExplainer: SongRankingExplainer,
    private val models: ModelRepository,
    private val hints: SpeechHints,
    private val runner: CommandRunner,
    private val spotifyRemote: SpotifyRemote,
    private val phraseBuilder: PhraseBuilder,
) : ViewModel() {

    private val _uiState = MutableStateFlow(VoiceTestUiState())
    val uiState: StateFlow<VoiceTestUiState> = _uiState.asStateFlow()

    private var job: Job? = null
    private var probeJob: Job? = null

    init {
        _uiState.value = _uiState.value.copy(builder = CommandBuilderUiState(step = phraseBuilder.step(emptyList())))
        // Starts on what Command uses now, which is the one thing that can be tested here without changing a setting
        viewModelScope.launch {
            val state = models.load()
            val choices = ModelResolver.speechChoices(state)
            _uiState.value = _uiState.value.copy(choices = choices)
            val start = choices.firstOrNull { it.modelId == state.activeSpeechId } ?: choices.firstOrNull()
            if (start != null) select(start)
        }
    }

    /** Picks the engine of the next listening. Not while it listens. */
    fun onChoose(choice: SpeechChoice) {
        if (_uiState.value.phase != VoiceTestPhase.Idle) return
        viewModelScope.launch { select(choice) }
    }

    private suspend fun select(choice: SpeechChoice) {
        _uiState.value = _uiState.value.copy(choice = choice, model = modelOf(choice))
    }

    private suspend fun modelOf(choice: SpeechChoice): String? =
        if (choice.isOnDevice) null else ModelResolver.speechTarget(models.load(), choice.modelId, null).endpoint?.model

    /**
     * The button under the result: carries out the command of the result on screen, for real but without a sound, and shows what it would say. When
     * the command has a part that comes after (the words of a wishlist item, then the answer to its question), the button is for that part instead:
     * it listens for it, and the result of each part is shown in turn.
     */
    fun onCarryOut() {
        val state = _uiState.value
        val heard = state.outcome as? VoiceTestOutcome.Heard ?: return
        if (state.phase != VoiceTestPhase.Idle) return
        if (heard.nextStage != null) {
            startListening(forStage = true)
            return
        }
        _uiState.value = state.copy(phase = VoiceTestPhase.Running)
        job = viewModelScope.launch {
            val report = runner.carryOut(heard.trace.command, heard.trace.transcript)
            _uiState.update { current ->
                val outcome = current.outcome
                // Only if the result on screen is still the one that ran
                val updated = if (outcome is VoiceTestOutcome.Heard && outcome.trace === heard.trace) outcome.copy(run = report) else outcome
                current.copy(phase = VoiceTestPhase.Idle, outcome = updated)
            }
        }
    }

    /** Says [text], one of the lines that the carried out command says, with the voice of the app, as often as it is tapped. */
    fun onNarrate(text: String) {
        val state = _uiState.value
        if (state.outcome !is VoiceTestOutcome.Heard || state.phase != VoiceTestPhase.Idle) return
        _uiState.value = state.copy(phase = VoiceTestPhase.Speaking)
        job = viewModelScope.launch {
            try {
                runner.speak(listOf(text))
            } finally {
                _uiState.update { it.copy(phase = VoiceTestPhase.Idle) }
            }
        }
    }

    /** Chooses between speaking and typing the next command. Not while a command is being worked on. */
    fun onInputChange(input: VoiceTestInput) {
        if (_uiState.value.phase != VoiceTestPhase.Idle) return
        // What was built is the text of the command, which can then be edited in the written input
        val state = _uiState.value
        _uiState.value = if (input == VoiceTestInput.Constructed) {
            state.copy(input = input, typedText = builtText(state.builder.tokens))
        } else {
            state.copy(input = input)
        }
    }

    /** Adds a word that the command book offers next. */
    fun onBuilderWord(word: String) {
        val builder = _uiState.value.builder
        if (_uiState.value.phase != VoiceTestPhase.Idle || word !in builder.step.words) return
        setTokens(builder.tokens + BuilderToken.Word(word), builder.slotText)
    }

    fun onBuilderSlotTextChange(text: String) {
        _uiState.update { it.copy(builder = it.builder.copy(slotText = text)) }
    }

    /** Adds the text typed for the free part called [name], when the book has one there. */
    fun onBuilderAddSlot(name: String) {
        val builder = _uiState.value.builder
        val text = builder.slotText.trim()
        if (_uiState.value.phase != VoiceTestPhase.Idle || text.isEmpty() || name !in builder.step.slots) return
        setTokens(builder.tokens + BuilderToken.Slot(name, text), slotText = "")
    }

    /** Takes the token at [index] out, and what came after it, which may no longer fit. */
    fun onBuilderRemove(index: Int) {
        val builder = _uiState.value.builder
        if (_uiState.value.phase != VoiceTestPhase.Idle || index !in builder.tokens.indices) return
        setTokens(builder.tokens.take(index), builder.slotText)
    }

    private fun setTokens(tokens: List<BuilderToken>, slotText: String) {
        _uiState.update {
            it.copy(
                typedText = builtText(tokens),
                builder = CommandBuilderUiState(tokens = tokens, step = phraseBuilder.step(tokens), slotText = slotText),
            )
        }
    }

    private fun builtText(tokens: List<BuilderToken>) = tokens.joinToString(" ") { it.text }

    fun onTypedTextChange(text: String) {
        _uiState.value = _uiState.value.copy(typedText = text)
    }

    /** Sends the typed command: from here on it is handled exactly as the text of a listening is. */
    fun onSendTyped() {
        val state = _uiState.value
        val text = state.typedText.trim()
        if (text.isEmpty() || state.phase != VoiceTestPhase.Idle) return
        // A command that is still being built is not sent before it is a whole phrase of the book
        if (state.input == VoiceTestInput.Constructed && !state.builder.step.canFinish) return
        runner.dropStage()
        _uiState.value = state.copy(phase = VoiceTestPhase.Working, outcome = VoiceTestOutcome.None, sentHints = emptyList())
        job = viewModelScope.launch {
            val outcome = try {
                heard(choice = null, model = null, text = text)
            } finally {
                _uiState.update { it.copy(phase = VoiceTestPhase.Idle) }
            }
            _uiState.update { it.copy(outcome = outcome) }
        }
    }

    /** Switches the hints of the next listening on or off, to compare the transcripts. Not while it listens. */
    fun onUseHints(use: Boolean) {
        if (_uiState.value.phase != VoiceTestPhase.Idle) return
        _uiState.value = _uiState.value.copy(useHints = use)
    }

    /** Sends the Spotify search of the last result again, and shows the new answer in its place. */
    fun onRetryRanking() {
        val state = _uiState.value
        val heard = state.outcome as? VoiceTestOutcome.Heard ?: return
        val command = heard.trace.command as? VoiceCommand.PlaySong ?: return
        if (state.isRetryingRanking || state.phase != VoiceTestPhase.Idle) return
        _uiState.value = state.copy(isRetryingRanking = true)
        viewModelScope.launch {
            val ranking = try {
                rankingExplainer.explain(command.query, command.kind)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("The Spotify search failed again", e, tag = "Voice")
                SongRankingReport.Failed("${e::class.simpleName}: ${e.message}")
            }
            _uiState.update { current ->
                val outcome = current.outcome
                // Only if the result on screen is still the one that was retried
                val updated = if (outcome is VoiceTestOutcome.Heard && outcome.trace === heard.trace) outcome.copy(ranking = ranking) else outcome
                current.copy(outcome = updated, isRetryingRanking = false)
            }
        }
    }

    /** Plays the fixed track through the Spotify App Remote now. */
    fun onProbePlayNow() = startProbe(delaySeconds = 0)

    /** Plays it after a countdown, so that Bar can be put in the background and Spotify closed first. */
    fun onProbePlayLater() = startProbe(delaySeconds = probeDelaySeconds)

    private fun startProbe(delaySeconds: Int) {
        if (_uiState.value.spotifyProbe.phase != SpotifyProbePhase.Idle) return
        probeJob = viewModelScope.launch {
            for (left in delaySeconds downTo 1) {
                setProbe(SpotifyProbeUiState(SpotifyProbePhase.Waiting, secondsLeft = left, result = _uiState.value.spotifyProbe.result))
                delay(1000)
            }
            setProbe(SpotifyProbeUiState(SpotifyProbePhase.Playing, result = _uiState.value.spotifyProbe.result))
            val result = try {
                spotifyRemote.play(probeTrackUri)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("The Spotify App Remote probe failed", e, tag = "Voice")
                RemoteResult.Failed("play", e::class.simpleName.orEmpty(), e.message.orEmpty())
            }
            setProbe(SpotifyProbeUiState(SpotifyProbePhase.Idle, result = result))
        }
    }

    private fun setProbe(probe: SpotifyProbeUiState) {
        _uiState.update { it.copy(spotifyProbe = probe) }
    }

    /** The one button: starts listening, and ends it while it listens. */
    fun onMicTap() {
        when (_uiState.value.phase) {
            VoiceTestPhase.Idle -> startListening(forStage = false)
            VoiceTestPhase.Listening -> {
                _uiState.value = _uiState.value.copy(phase = VoiceTestPhase.Working)
                speech.stopListening()
            }

            VoiceTestPhase.Working -> Unit
            VoiceTestPhase.Running, VoiceTestPhase.Speaking -> stopRunning()
        }
    }

    /** Cuts off the command that runs, or what is being said. */
    private fun stopRunning() {
        job?.cancel()
        runner.stop()
        _uiState.value = _uiState.value.copy(phase = VoiceTestPhase.Idle)
    }

    /** Listens for a command, or ([forStage]) for the part of the command on screen that waits for words: its result is added to the one on screen. */
    private fun startListening(forStage: Boolean) {
        val choice = _uiState.value.choice
        val model = _uiState.value.model
        if (forStage) {
            _uiState.value = _uiState.value.copy(phase = VoiceTestPhase.Listening)
            job = viewModelScope.launch { listenForStage(choice) }
            return
        }
        runner.dropStage()
        _uiState.value = _uiState.value.copy(phase = VoiceTestPhase.Listening, outcome = VoiceTestOutcome.None, sentHints = emptyList())
        job = viewModelScope.launch {
            val sent = if (_uiState.value.useHints) hints.refresh() else emptyList()
            _uiState.value = _uiState.value.copy(sentHints = sent)
            speech.start(choice, sent)
            val outcome = try {
                outcomeOf(choice, model, speech.awaitResult())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("The voice test failed", e, tag = "Voice")
                VoiceTestOutcome.Failed(choice, model, "${e::class.simpleName}: ${e.message}")
            }
            _uiState.value = _uiState.value.copy(phase = VoiceTestPhase.Idle, outcome = outcome)
        }
    }

    /** The words of a stage are not a command, so no hints are sent, as in the real listening that follows a first part. */
    private suspend fun listenForStage(choice: SpeechChoice) {
        val before = _uiState.value.outcome as? VoiceTestOutcome.Heard ?: return
        speech.start(choice, emptyList())
        val stage = try {
            when (val result = speech.awaitResult()) {
                is ExplicitSpeechResult.Text -> {
                    _uiState.update { it.copy(phase = VoiceTestPhase.Running) }
                    StageRun(result.text, runner.carryOutStage(result.text))
                }
                ExplicitSpeechResult.NothingHeard -> StageRun(null, runner.carryOutStage(null))
                is ExplicitSpeechResult.Error -> {
                    runner.dropStage()
                    StageRun(null, RunReport.Failed(result.reason))
                }
            }
        } catch (e: CancellationException) {
            runner.dropStage()
            throw e
        } catch (e: Exception) {
            Logger.e("The stage of the voice test failed", e, tag = "Voice")
            runner.dropStage()
            StageRun(null, RunReport.Failed("${e::class.simpleName}: ${e.message}"))
        }
        _uiState.update { current ->
            val outcome = current.outcome
            // Only if the result on screen is still the one that the stage belongs to
            val updated = if (outcome is VoiceTestOutcome.Heard && outcome.trace === before.trace) outcome.copy(stages = outcome.stages + stage) else outcome
            current.copy(phase = VoiceTestPhase.Idle, outcome = updated)
        }
    }

    private suspend fun outcomeOf(choice: SpeechChoice, model: String?, result: ExplicitSpeechResult): VoiceTestOutcome = when (result) {
        ExplicitSpeechResult.NothingHeard -> VoiceTestOutcome.NothingHeard(choice, model)
        is ExplicitSpeechResult.Error -> VoiceTestOutcome.Failed(choice, model, result.reason)
        is ExplicitSpeechResult.Text -> heard(choice, model, result.text)
    }

    private suspend fun rankingOf(query: String, kind: MusicKind): SongRankingReport = try {
        rankingExplainer.explain(query, kind)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Logger.e("The Spotify search failed", e, tag = "Voice")
        SongRankingReport.Failed("${e::class.simpleName}: ${e.message}")
    }

    /** What the steps of the test make of [text], however it came: heard by [choice] or typed ([choice] null). The same for both. */
    private suspend fun heard(choice: SpeechChoice?, model: String?, text: String): VoiceTestOutcome.Heard {
        val trace = intentParser.explain(text)
        val command = trace.command
        if (command == null) Logger.w("No command matched: $text", tag = "Voice")
        val ranking = if (command is VoiceCommand.PlaySong) rankingOf(command.query, command.kind) else null
        return VoiceTestOutcome.Heard(choice, model, trace, command?.let { parameters.of(it) }.orEmpty(), ranking)
    }

    override fun onCleared() {
        job?.cancel()
        runner.dropStage()
        probeJob?.cancel()
        runner.stop()
        speech.cancel()
    }

    private companion object {
        /** "Never Gonna Give You Up": a track everyone knows, so that what plays is not in doubt. */
        const val probeTrackUri = "spotify:track:4cOdK2wGLETKBW3PvgPWqT"
        const val probeDelaySeconds = 10
    }
}
