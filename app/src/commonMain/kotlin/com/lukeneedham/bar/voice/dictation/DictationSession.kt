package com.lukeneedham.bar.voice.dictation

import com.lukeneedham.bar.voice.bike.SpeechToText
import com.lukeneedham.bar.voice.notes.ClipboardGateway
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * One dictation at a time: listen, then put the transcript into the field that had the focus. Tap to start, tap to stop (and insert). It never ends by itself, however long it takes or silent it is: only a tap ends it. There is no way to cancel, the text can be deleted after.
 *
 * The transcript is cleaned first ([DictationCleaner]: the user's typing rules, with the language model's help when it is set up).
 *
 * It only types. The transcript goes through no intent parser and no command executor, so nothing said can run anything; there is no
 * spoken answer and no audio focus either. It finds the focused field when it starts and again when the text is back, and only types
 * into the same one: otherwise the text goes to the clipboard.
 *
 * Everything runs on the main thread: [scope] must be a main scope.
 */
class DictationSession(
    private val speech: SpeechToText,
    private val fields: FieldInserter,
    private val clipboard: ClipboardGateway,
    private val cleaner: DictationCleaner,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow(DictationState())
    val state: StateFlow<DictationState> = _state.asStateFlow()

    private val _events = Channel<DictationEvent>(Channel.BUFFERED)
    val events: Flow<DictationEvent> = _events.receiveAsFlow()

    private var job: Job? = null
    private var target: FieldRef? = null

    fun onTap() {
        when (_state.value.phase) {
            DictationPhase.Idle -> start()
            DictationPhase.Listening -> {
                // Working at once: the transcript can take seconds, and the bar must not say listening while it no longer does
                _state.value = DictationState(DictationPhase.Working)
                speech.stopListening()
            }
            DictationPhase.Working -> Unit
        }
    }

    /** Listens, from the start of a recording. Does nothing while a dictation is going on. */
    fun start() {
        if (_state.value.phase != DictationPhase.Idle) return
        target = fields.focusedField()
        _state.value = DictationState(DictationPhase.Listening)
        _events.trySend(DictationEvent.Started)
        speech.start()
        job = scope.launch {
            val own = currentCoroutineContext()[Job]
            try {
                val text = speech.awaitResult()
                _state.value = DictationState(DictationPhase.Working)
                deliver(text)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("Dictation failed", e, tag = "Dictation")
                _events.trySend(DictationEvent.NotHeard)
            } finally {
                // A cancel followed by a new start must not be set back to idle by the old run ending.
                if (job === own) _state.value = DictationState()
            }
        }
    }

    /** Drops the recording without inserting anything: only for the bar being taken down, there is no button for it. Safe to call again. */
    fun cancel() {
        job?.cancel()
        job = null
        speech.cancel()
        _state.value = DictationState()
    }

    private suspend fun deliver(text: String?) {
        if (text.isNullOrBlank()) {
            _events.trySend(DictationEvent.NotHeard)
            return
        }
        Logger.d("Dictated ${text.length} characters", tag = "Dictation")
        val formatted = cleaner.clean(text)
        val field = fields.focusedField()
        val began = target
        val inserted = field != null && field == began && fields.insert(field, formatted)
        if (!inserted) {
            clipboard.copy(formatted)
            _events.trySend(DictationEvent.Copied)
            return
        }
        _events.trySend(DictationEvent.Inserted)
    }
}
