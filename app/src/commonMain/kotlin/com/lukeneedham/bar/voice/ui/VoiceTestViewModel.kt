package com.lukeneedham.bar.voice.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.bar.voice.bike.CommandRunner
import com.lukeneedham.bar.voice.bike.IntentParser
import com.lukeneedham.bar.voice.bike.SpeechHints
import com.lukeneedham.bar.voice.bike.VoiceCommand
import com.lukeneedham.bar.voice.bike.VoiceCommandParameters
import com.lukeneedham.bar.voice.models.ModelRepository
import com.lukeneedham.bar.voice.models.ModelResolver
import com.lukeneedham.bar.voice.songs.SongRankingExplainer
import com.lukeneedham.bar.voice.songs.SongRankingReport
import com.lukeneedham.bar.voice.whisper.ExplicitSpeechResult
import com.lukeneedham.bar.voice.whisper.ExplicitSpeechToText
import com.lukeneedham.bar.voice.whisper.SpeechChoice
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Listens once, with the engine that was picked by hand and no other, and shows how the text was understood. If the engine cannot do it
 * (no key, offline, an error answer) the error is shown: there is no fallback. By default nothing is carried out: no command runs and the
 * language model is not asked, and a song to play is searched and ranked, but not played. With the run switch on, the command is then carried
 * out for real and its answer spoken, as in Bike Mode.
 */
class VoiceTestViewModel(
    private val speech: ExplicitSpeechToText,
    private val intentParser: IntentParser,
    private val parameters: VoiceCommandParameters,
    private val rankingExplainer: SongRankingExplainer,
    private val models: ModelRepository,
    private val hints: SpeechHints,
    private val runner: CommandRunner,
) : ViewModel() {

    private val _uiState = MutableStateFlow(VoiceTestUiState())
    val uiState: StateFlow<VoiceTestUiState> = _uiState.asStateFlow()

    private var job: Job? = null

    init {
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

    /** Switches the carrying out of the command on or off, for the next listening. Not while it listens. */
    fun onRunCommand(run: Boolean) {
        if (_uiState.value.phase != VoiceTestPhase.Idle) return
        _uiState.value = _uiState.value.copy(runCommand = run)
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
                rankingExplainer.explain(command.query)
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

    /** The one button: starts listening, and ends it while it listens. */
    fun onMicTap() {
        when (_uiState.value.phase) {
            VoiceTestPhase.Idle -> startListening()
            VoiceTestPhase.Listening -> {
                _uiState.value = _uiState.value.copy(phase = VoiceTestPhase.Working)
                speech.stopListening()
            }

            VoiceTestPhase.Working -> Unit
            VoiceTestPhase.Running -> stopRunning()
        }
    }

    /** Cuts off the command that runs, and what it says. */
    private fun stopRunning() {
        job?.cancel()
        runner.stop()
        _uiState.value = _uiState.value.copy(phase = VoiceTestPhase.Idle)
    }

    private fun startListening() {
        val choice = _uiState.value.choice
        val model = _uiState.value.model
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
            if (outcome is VoiceTestOutcome.Heard && _uiState.value.runCommand) run(outcome)
        }
    }

    /** Carries out the command that [heard] came to, and adds what came of it to the result on screen. */
    private suspend fun run(heard: VoiceTestOutcome.Heard) {
        _uiState.value = _uiState.value.copy(phase = VoiceTestPhase.Running)
        val report = runner.run(heard.trace.command, heard.trace.transcript)
        _uiState.update { current ->
            val outcome = current.outcome
            // Only if the result on screen is still the one that ran
            val updated = if (outcome is VoiceTestOutcome.Heard && outcome.trace === heard.trace) outcome.copy(run = report) else outcome
            current.copy(phase = VoiceTestPhase.Idle, outcome = updated)
        }
    }

    private suspend fun outcomeOf(choice: SpeechChoice, model: String?, result: ExplicitSpeechResult): VoiceTestOutcome = when (result) {
        ExplicitSpeechResult.NothingHeard -> VoiceTestOutcome.NothingHeard(choice, model)
        is ExplicitSpeechResult.Error -> VoiceTestOutcome.Failed(choice, model, result.reason)
        is ExplicitSpeechResult.Text -> {
            val trace = intentParser.explain(result.text)
            val command = trace.command
            if (command == null) Logger.w("No command matched: ${result.text}", tag = "Voice")
            val ranking = if (command is VoiceCommand.PlaySong) rankingExplainer.explain(command.query) else null
            VoiceTestOutcome.Heard(choice, model, trace, command?.let { parameters.of(it) }.orEmpty(), ranking)
        }
    }

    override fun onCleared() {
        job?.cancel()
        runner.stop()
        speech.cancel()
    }
}
