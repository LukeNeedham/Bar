package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.AudioFocus
import com.lukeneedham.bar.voice.bike.CommandExecutor
import com.lukeneedham.bar.voice.bike.ContactResolver
import com.lukeneedham.bar.voice.bike.IntentParser
import com.lukeneedham.bar.voice.bike.MessageRecorder
import com.lukeneedham.bar.voice.bike.Phrase
import com.lukeneedham.bar.voice.bike.RecordedMessage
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
enum class VoiceSessionState {
    Idle,

    /** Listening to a command. */
    Listening,

    /** Recording a voice message: the next tap ends it. */
    Recording,
    Working,
}

/**
 * One voice command at a time, for the mic button: tap to listen, tap again to stop listening, and the command is run and its answer
 * spoken. A tap while it is working cuts it short.
 *
 * "Send a voice message to Judith" starts recording instead: the next tap ends the recording, and the audio file is kept in
 * [lastMessage]. Sending it on is not done yet.
 *
 * Everything runs on the main thread: [scope] must be a main scope.
 */
class VoiceSession(
    private val speech: SpeechToText,
    private val speaker: Speaker,
    private val focus: AudioFocus,
    private val recorder: MessageRecorder,
    private val contacts: ContactResolver,
    private val intentParser: IntentParser,
    private val executor: CommandExecutor,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow(VoiceSessionState.Idle)
    val state: StateFlow<VoiceSessionState> = _state.asStateFlow()

    private val _lastMessage = MutableStateFlow<RecordedMessage?>(null)

    /** The last voice message that was recorded and kept: an .m4a file in the app's storage. */
    val lastMessage: StateFlow<RecordedMessage?> = _lastMessage.asStateFlow()

    private var job: Job? = null

    fun onMicTap() {
        when (_state.value) {
            VoiceSessionState.Idle -> start()
            VoiceSessionState.Listening -> speech.stopListening()
            VoiceSessionState.Recording -> finishRecording()
            VoiceSessionState.Working -> cancel()
        }
    }

    /** Ends whatever is going on. Safe to call again. */
    fun cancel() {
        job?.cancel()
        job = null
        speech.cancel()
        recorder.cancel()
        speaker.stop()
        focus.abandon()
        _state.value = VoiceSessionState.Idle
    }

    private fun start() {
        focus.requestTransient()
        _state.value = VoiceSessionState.Listening
        speech.start()
        job = scope.launch {
            var isRecording = false
            try {
                val text = speech.awaitResult()
                _state.value = VoiceSessionState.Working
                isRecording = run(text)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("Voice command failed", e, tag = "Voice")
            } finally {
                if (isRecording) {
                    _state.value = VoiceSessionState.Recording
                } else {
                    focus.abandon()
                    _state.value = VoiceSessionState.Idle
                }
            }
        }
    }

    /** True when the command started a recording, which then keeps the session and the audio focus until the next tap. */
    private suspend fun run(text: String?): Boolean {
        if (text.isNullOrBlank()) {
            speaker.say(Phrase.NotUnderstood)
            return false
        }
        Logger.d("Heard: $text", tag = "Voice")
        val command = intentParser.parse(text)
        if (command is VoiceCommand.SendSignalVoice) return startRecording(contacts.contactName(command.contact))
        executor.execute(command)
        return false
    }

    private suspend fun startRecording(contactName: String): Boolean {
        speaker.say(Phrase.RecordingFor, contactName)
        if (recorder.start()) return true
        speaker.say(Phrase.RecordFailed)
        return false
    }

    private fun finishRecording() {
        _state.value = VoiceSessionState.Working
        job = scope.launch {
            try {
                val recorded = recorder.stop()
                if (recorded == null || recorded.durationMs < minMessageMs) {
                    recorded?.let(recorder::discard)
                    speaker.say(Phrase.MessageTooShort)
                } else {
                    val kept = recorder.keep(recorded)
                    _lastMessage.value = kept
                    Logger.i("Voice message kept: ${kept.path} (${kept.durationMs} ms)", tag = "Voice")
                    speaker.say(Phrase.MessageRecorded, (kept.durationMs / 1000).toInt())
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("Could not finish the voice message", e, tag = "Voice")
            } finally {
                focus.abandon()
                _state.value = VoiceSessionState.Idle
            }
        }
    }

    private companion object {
        const val minMessageMs = 1000L
    }
}
