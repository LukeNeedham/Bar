package com.lukeneedham.bar.voice.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.bar.voice.bike.IntentParser
import com.lukeneedham.bar.voice.bike.SpeechToText
import com.lukeneedham.bar.voice.bike.VoiceCommand
import com.lukeneedham.bar.voice.bike.VoiceCommandParameters
import com.lukeneedham.bar.voice.songs.SongRankingExplainer
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Listens once, on the engine the voice commands use, and shows how the text was understood. Nothing is carried out: no command runs and the
 * language model is not asked. A song to play is searched and ranked, but not played.
 */
class VoiceTestViewModel(
    private val speech: SpeechToText,
    private val intentParser: IntentParser,
    private val parameters: VoiceCommandParameters,
    private val rankingExplainer: SongRankingExplainer,
) : ViewModel() {

    private val _uiState = MutableStateFlow(VoiceTestUiState())
    val uiState: StateFlow<VoiceTestUiState> = _uiState.asStateFlow()

    private var job: Job? = null

    /** The one button: starts listening, and ends it while it listens. */
    fun onMicTap() {
        when (_uiState.value.phase) {
            VoiceTestPhase.Idle -> startListening()
            VoiceTestPhase.Listening -> {
                _uiState.value = _uiState.value.copy(phase = VoiceTestPhase.Working)
                speech.stopListening()
            }

            VoiceTestPhase.Working -> Unit
        }
    }

    private fun startListening() {
        _uiState.value = VoiceTestUiState(phase = VoiceTestPhase.Listening)
        speech.start()
        job = viewModelScope.launch {
            val outcome = try {
                outcomeOf(speech.awaitResult())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("The voice test failed", e, tag = "Voice")
                VoiceTestOutcome.NothingHeard
            }
            _uiState.value = VoiceTestUiState(phase = VoiceTestPhase.Idle, outcome = outcome)
        }
    }

    private suspend fun outcomeOf(text: String?): VoiceTestOutcome {
        if (text.isNullOrBlank()) return VoiceTestOutcome.NothingHeard
        val trace = intentParser.explain(text)
        val command = trace.command
        val ranking = if (command is VoiceCommand.PlaySong) rankingExplainer.explain(command.query) else null
        return VoiceTestOutcome.Heard(trace, parameters.of(command), ranking)
    }

    override fun onCleared() {
        job?.cancel()
        speech.cancel()
    }
}
