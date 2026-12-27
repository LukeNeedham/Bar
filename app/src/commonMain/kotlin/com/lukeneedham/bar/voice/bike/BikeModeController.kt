package com.lukeneedham.bar.voice.bike

import com.lukeneedham.bar.voice.wishlist.WishlistFlow
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * The state machine of Bike Mode. The headset button calls [onTrigger]; unplugging the headset (or the exit gesture) calls [exit]. It only
 * steps the parts in order: listening is [SpeechToText], commands are [CommandExecutor], voice messages are [VoiceMessageFlow].
 *
 * Everything runs on the main thread: [scope] must be a main scope.
 */
class BikeModeController(
    private val speech: SpeechToText,
    private val recorder: MessageRecorder,
    private val speaker: Speaker,
    private val player: VoicePlayer,
    private val signal: SignalSender,
    private val focus: AudioFocus,
    private val music: MusicController,
    private val headset: HeadsetMonitor,
    private val intentParser: IntentParser,
    private val hints: SpeechHints,
    private val confirmationParser: ConfirmationParser,
    private val executor: CommandExecutor,
    private val contacts: ContactResolver,
    private val messages: VoiceMessageFlow,
    private val songs: SongChoiceFlow,
    private val wishlist: WishlistFlow,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow(BikeModeState.Inactive)
    val state: StateFlow<BikeModeState> = _state.asStateFlow()

    private val _exitProgress = MutableStateFlow(0f)

    /** How far the exit gesture (two fingers held) has come, from 0 to 1. */
    val exitProgress: StateFlow<Float> = _exitProgress.asStateFlow()

    fun onExitProgress(progress: Float) {
        _exitProgress.value = if (_state.value == BikeModeState.Inactive) 0f else progress.coerceIn(0f, 1f)
    }

    private var kind = RecordingKind.Command
    private var job: Job? = null
    private var tapJob: Job? = null
    private var taps = 0

    /** Starts Bike Mode. False, and nothing happens, when no wired headset is plugged in. */
    fun enter(): Boolean {
        if (_state.value != BikeModeState.Inactive) return true
        if (!headset.isConnected()) return false
        headset.start(::exit)
        _state.value = BikeModeState.IdleMusic
        return true
    }

    /**
     * Short presses of the headset button, only while Bike Mode is idle. They are counted until [tapWindowMs] passes without another:
     * one plays or pauses the music (its normal job), two skip to the next song, three or more go to the previous song.
     */
    fun onShortPress() {
        if (_state.value != BikeModeState.IdleMusic) return
        taps++
        tapJob?.cancel()
        tapJob = scope.launch {
            delay(tapWindowMs)
            val count = taps
            taps = 0
            if (_state.value != BikeModeState.IdleMusic) return@launch
            when (count) {
                1 -> music.togglePlayPause()
                2 -> music.skipToNext()
                else -> music.skipToPrevious()
            }
        }
    }

    private fun clearTaps() {
        tapJob?.cancel()
        tapJob = null
        taps = 0
    }

    /** A long press of the headset button: starts recording, ends it, or cuts short what is being said and starts recording. */
    fun onTrigger() {
        clearTaps()
        when (_state.value) {
            BikeModeState.IdleMusic -> startRecording(answerKind())
            BikeModeState.Recording -> stopRecording()
            BikeModeState.ExecutingAction -> interrupt()
            BikeModeState.Processing, BikeModeState.Inactive -> Unit
        }
    }

    /** Ends Bike Mode from any state. Safe to call again. */
    fun exit() {
        if (_state.value == BikeModeState.Inactive) return
        _state.value = BikeModeState.Inactive
        _exitProgress.value = 0f
        clearTaps()
        job?.cancel()
        job = null
        speech.cancel()
        recorder.cancel()
        speaker.stop()
        player.stop()
        signal.cancel()
        messages.discard()
        songs.discard()
        wishlist.discard()
        executor.endConversation()
        focus.abandon()
        headset.stop()
    }

    /** False when the voice message could not be recorded; the state is then [BikeModeState.ExecutingAction] again, for the caller to say so. */
    private fun startRecording(newKind: RecordingKind): Boolean {
        kind = newKind
        focus.requestTransient()
        _state.value = BikeModeState.Recording
        if (newKind == RecordingKind.VoiceMessage) {
            if (recorder.start()) return true
            _state.value = BikeModeState.ExecutingAction
            return false
        }
        // The answer to a question (yes, send it, the second one) is not a command: no hints
        speech.start(if (newKind == RecordingKind.Command) hints.latest else emptyList())
        hints.refreshSoon()
        job = scope.launch { onTranscript(speech.awaitResult()) }
        return true
    }

    /** What the next recording is for: the answer to a question that waits, else a command. */
    private fun answerKind(): RecordingKind = when {
        songs.hasPending -> RecordingKind.SongChoice
        wishlist.hasPending -> RecordingKind.Wishlist
        messages.hasPending -> RecordingKind.Confirmation
        else -> RecordingKind.Command
    }

    private suspend fun recordMessage() {
        if (!startRecording(RecordingKind.VoiceMessage)) speaker.say(Phrase.RecordFailed)
    }

    private fun stopRecording() {
        _state.value = BikeModeState.Processing
        if (kind == RecordingKind.VoiceMessage) {
            startJob { runAction { messages.finishRecording() } }
        } else {
            speech.stopListening()
        }
    }

    /** Cuts short what is being said and straight away listens again, so the rider can answer or give the next command. */
    private fun interrupt() {
        job?.cancel()
        speaker.stop()
        player.stop()
        startRecording(answerKind())
    }

    private suspend fun onTranscript(text: String?) {
        _state.value = BikeModeState.Processing
        if (text.isNullOrBlank()) {
            runAction { speaker.say(Phrase.NotUnderstood) }
            return
        }
        Logger.d("Heard: $text", tag = "BikeMode")
        if (kind == RecordingKind.SongChoice) {
            runAction { songs.handle(text) }
        } else if (kind == RecordingKind.Wishlist) {
            runAction {
                wishlist.handle(text)
                if (wishlist.isDictating) startRecording(RecordingKind.Wishlist)
            }
        } else if (kind == RecordingKind.Confirmation) {
            runAction { if (messages.handle(confirmationParser.parse(text))) recordMessage() }
        } else {
            val matched = when (val result = intentParser.parse(text)) {
                is IntentResult.NoMatch -> {
                    Logger.w("No command matched, asking the language model: ${result.transcript}", tag = "BikeMode")
                    VoiceCommand.Unmatched(result.transcript)
                }
                is IntentResult.Matched -> result.command
            }
            Logger.d("Command: $matched", tag = "BikeMode")
            runAction {
                // The language model may turn an unmatched request into a command, even the voice message one
                val command = executor.resolve(matched)
                if (command is VoiceCommand.SendSignalVoice) {
                    messages.begin(contacts.contactName(command.contact))
                    recordMessage()
                } else if (command is VoiceCommand.AddWishlistItem) {
                    wishlist.begin(command.app, command.text)
                    if (wishlist.isDictating) startRecording(RecordingKind.Wishlist)
                } else {
                    executor.execute(command)
                }
            }
        }
    }

    private fun startJob(block: suspend () -> Unit) {
        job?.cancel()
        job = scope.launch { block() }
    }

    /** Runs [block] as the action of this turn, and goes back to idle after it unless it started a recording. */
    private suspend fun runAction(block: suspend () -> Unit) {
        _state.value = BikeModeState.ExecutingAction
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("Action failed", e, tag = "BikeMode")
        }
        finish()
    }

    private fun finish() {
        val current = _state.value
        if (current == BikeModeState.ExecutingAction || current == BikeModeState.Processing) {
            focus.abandon()
            _state.value = BikeModeState.IdleMusic
        }
    }

    private companion object {
        /** How long to wait for another tap before the taps so far count. */
        const val tapWindowMs = 350L
    }
}
