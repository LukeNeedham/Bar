package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.AudioFocus
import com.lukeneedham.bar.voice.bike.CommandExecutor
import com.lukeneedham.bar.voice.bike.ConfirmationParser
import com.lukeneedham.bar.voice.bike.ContactResolver
import com.lukeneedham.bar.voice.bike.IntentParser
import com.lukeneedham.bar.voice.bike.IntentResult
import com.lukeneedham.bar.voice.bike.MessageRecorder
import com.lukeneedham.bar.voice.bike.Phrase
import com.lukeneedham.bar.voice.bike.Speaker
import com.lukeneedham.bar.voice.bike.SpeechHints
import com.lukeneedham.bar.voice.bike.SpeechToText
import com.lukeneedham.bar.voice.bike.VoiceCommand
import com.lukeneedham.bar.voice.bike.VoiceMessageFlow
import com.lukeneedham.bar.voice.wishlist.WishlistFlow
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

    /** Listening to a command, or to what to do with a recorded voice message. */
    Listening,

    /** Recording a voice message: the next tap ends it. */
    Recording,
    Working,
}

/**
 * One voice command at a time, for the mic button: tap to listen, tap again to stop listening, and the command is run and its answer
 * spoken. A tap while it is working cuts it short.
 *
 * "Send a voice message to Judith" records instead, until the next tap. The next listening is then for what to do with the message
 * (hear it, send it, record it again, cancel it), as in Bike Mode, which this shares [VoiceMessageFlow] with.
 *
 * "New wishlist item for Lyric Tutor" listens again for the item, and then for the answer to "Start work on it now?" ([WishlistFlow]).
 *
 * Everything runs on the main thread: [scope] must be a main scope.
 */
class VoiceSession(
    private val speech: SpeechToText,
    private val speaker: Speaker,
    private val focus: AudioFocus,
    private val recorder: MessageRecorder,
    private val contacts: ContactResolver,
    private val messages: VoiceMessageFlow,
    private val confirmationParser: ConfirmationParser,
    private val intentParser: IntentParser,
    private val hints: SpeechHints,
    private val executor: CommandExecutor,
    private val wishlist: WishlistFlow,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow(VoiceSessionState.Idle)
    val state: StateFlow<VoiceSessionState> = _state.asStateFlow()

    private var job: Job? = null

    fun onMicTap() {
        when (_state.value) {
            VoiceSessionState.Idle -> start()
            VoiceSessionState.Listening -> stopListening()
            VoiceSessionState.Recording -> finishRecording()
            VoiceSessionState.Working -> cancel()
        }
    }

    /**
     * The tap that ends the listening. The bar shows it at once, as working: the answer of the speech model can take seconds, and until it is
     * there the state would still say listening, which it no longer is.
     */
    private fun stopListening() {
        _state.value = VoiceSessionState.Working
        speech.stopListening()
    }

    /** Ends whatever is going on, and drops a voice message that waits for an answer. Safe to call again. */
    fun cancel() {
        job?.cancel()
        job = null
        speech.cancel()
        recorder.cancel()
        speaker.stop()
        messages.discard()
        wishlist.discard()
        focus.abandon()
        _state.value = VoiceSessionState.Idle
    }

    private fun start() {
        val isConfirmation = messages.hasPending
        val isWishlist = !isConfirmation && wishlist.hasPending
        focus.requestTransient()
        _state.value = VoiceSessionState.Listening
        // The answer to a question about a voice message, and the words of a wishlist item, are not commands: no hints
        speech.start(if (isConfirmation || isWishlist) emptyList() else hints.latest)
        hints.refreshSoon()
        job = scope.launch {
            var isRecording = false
            var listensAgain = false
            try {
                val text = speech.awaitResult()
                _state.value = VoiceSessionState.Working
                if (isWishlist) {
                    wishlist.handle(text)
                } else {
                    isRecording = if (isConfirmation) confirm(text) else run(text)
                }
                // The item itself is the next thing said
                listensAgain = wishlist.isDictating
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("Voice command failed", e, tag = "Voice")
            } finally {
                if (listensAgain) {
                    start()
                } else if (isRecording) {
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
        val matched = when (val result = intentParser.parse(text)) {
            is IntentResult.Matched -> result.command
            is IntentResult.NoMatch -> {
                // The language model picks a tool or answers; the speaker of Command only writes it in the bar
                Logger.w("No command matched, asking the language model: ${result.transcript}", tag = "Voice")
                VoiceCommand.Unmatched(result.transcript)
            }
        }
        val command = executor.resolve(matched)
        if (command is VoiceCommand.SendSignalVoice) {
            messages.begin(contacts.contactName(command.contact))
            return startRecording()
        }
        if (command is VoiceCommand.AddWishlistItem) {
            wishlist.begin(command.app, command.text)
            return false
        }
        executor.execute(command)
        return false
    }

    /** What to do with the voice message that was recorded. True when it is to be recorded again. */
    private suspend fun confirm(text: String?): Boolean {
        if (text.isNullOrBlank()) {
            speaker.say(Phrase.NotUnderstood)
            return false
        }
        Logger.d("Heard: $text", tag = "Voice")
        return messages.handle(confirmationParser.parse(text)) && startRecording()
    }

    private suspend fun startRecording(): Boolean {
        if (recorder.start()) return true
        speaker.say(Phrase.RecordFailed)
        return false
    }

    private fun finishRecording() {
        _state.value = VoiceSessionState.Working
        job = scope.launch {
            try {
                messages.finishRecording()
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
}
