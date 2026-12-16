package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.AudioFocus
import com.lukeneedham.bar.voice.bike.CommandExecutor
import com.lukeneedham.bar.voice.bike.IntentParser
import com.lukeneedham.bar.voice.bike.Phrase
import com.lukeneedham.bar.voice.bike.Speaker
import com.lukeneedham.bar.voice.bike.SpeechToText
import com.lukeneedham.bar.voice.bike.VoiceCommand
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Where one voice command, started from the mic button of the bar, is. */
enum class VoiceSessionState { Idle, Listening, Working }

/**
 * One voice command at a time, for the mic button: tap to listen, tap again to stop listening, and the command is run and its answer
 * spoken. A tap while it is working cuts it short. Bike Mode has its own [com.lukeneedham.bar.voice.bike.BikeModeController], which
 * is driven by the headset button; the two share the speech, the command parser and the executor.
 *
 * Voice messages to Signal are only in Bike Mode: here they are not understood.
 *
 * Everything runs on the main thread: [scope] must be a main scope.
 */
class VoiceSession(
    private val speech: SpeechToText,
    private val speaker: Speaker,
    private val focus: AudioFocus,
    private val intentParser: IntentParser,
    private val executor: CommandExecutor,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow(VoiceSessionState.Idle)
    val state: StateFlow<VoiceSessionState> = _state.asStateFlow()

    private var job: Job? = null

    fun onMicTap() {
        when (_state.value) {
            VoiceSessionState.Idle -> start()
            VoiceSessionState.Listening -> speech.stopListening()
            VoiceSessionState.Working -> cancel()
        }
    }

    /** Ends whatever is going on. Safe to call again. */
    fun cancel() {
        job?.cancel()
        job = null
        speech.cancel()
        speaker.stop()
        focus.abandon()
        _state.value = VoiceSessionState.Idle
    }

    private fun start() {
        focus.requestTransient()
        _state.value = VoiceSessionState.Listening
        speech.start()
        job = scope.launch {
            try {
                val text = speech.awaitResult()
                _state.value = VoiceSessionState.Working
                run(text)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("Voice command failed", e, tag = "Voice")
            } finally {
                focus.abandon()
                _state.value = VoiceSessionState.Idle
            }
        }
    }

    private suspend fun run(text: String?) {
        if (text.isNullOrBlank()) {
            speaker.say(Phrase.NotUnderstood)
            return
        }
        Logger.d("Heard: $text", tag = "Voice")
        val command = intentParser.parse(text)
        if (command is VoiceCommand.SendSignalVoice) speaker.say(Phrase.NotUnderstood) else executor.execute(command)
    }
}
