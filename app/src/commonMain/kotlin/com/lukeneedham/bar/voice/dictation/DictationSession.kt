package com.lukeneedham.bar.voice.dictation

import com.lukeneedham.bar.voice.bike.SpeechToText
import com.lukeneedham.bar.voice.notes.ClipboardGateway
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * One dictation at a time: listen, then put the transcript into the field that had the focus. Tap to start, tap to stop (and insert).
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
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow(DictationState())
    val state: StateFlow<DictationState> = _state.asStateFlow()

    private val _events = Channel<DictationEvent>(Channel.BUFFERED)
    val events: Flow<DictationEvent> = _events.receiveAsFlow()

    private var job: Job? = null
    private var target: FieldRef? = null
    private var receipt: InsertReceipt? = null

    fun onTap() {
        when (_state.value.phase) {
            DictationPhase.Idle -> start()
            DictationPhase.Listening -> speech.stopListening()
            DictationPhase.Working -> cancel()
        }
    }

    /** Listens, from the start of a recording. Does nothing while a dictation is going on. */
    fun start() {
        if (_state.value.phase != DictationPhase.Idle) return
        receipt = null
        target = fields.focusedField()
        _state.value = DictationState(phase = DictationPhase.Listening)
        _events.trySend(DictationEvent.Started)
        speech.start()
        job = scope.launch {
            val own = currentCoroutineContext()[Job]
            val levels = launch { speech.level.collect { level -> _state.update { it.copy(level = level) } } }
            val clock = launch { tick() }
            try {
                val text = speech.awaitResult()
                clock.cancel()
                levels.cancel()
                _state.value = DictationState(phase = DictationPhase.Working)
                deliver(text)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("Dictation failed", e, tag = "Dictation")
                _events.trySend(DictationEvent.NotHeard)
            } finally {
                clock.cancel()
                levels.cancel()
                // A cancel followed by a new start must not be set back to idle by the old run ending.
                if (job === own) _state.value = DictationState()
            }
        }
    }

    /** Drops the recording without inserting anything. Safe to call again. */
    fun cancel() {
        job?.cancel()
        job = null
        speech.cancel()
        _state.value = DictationState()
    }

    /** Takes back the last insert, if the field still holds it. */
    fun undo(): Boolean {
        val last = receipt ?: return false
        receipt = null
        return fields.undo(last)
    }

    /** Counts the length of the recording, and ends it at [maxDurationMs]. No clock is read: the count is the number of ticks. */
    private suspend fun tick() {
        while (true) {
            delay(tickMs)
            val elapsed = _state.updateAndGetElapsed()
            if (elapsed >= maxDurationMs) {
                speech.stopListening()
                return
            }
        }
    }

    private fun MutableStateFlow<DictationState>.updateAndGetElapsed(): Long {
        update { it.copy(elapsedMs = it.elapsedMs + tickMs) }
        return value.elapsedMs
    }

    private fun deliver(text: String?) {
        if (text.isNullOrBlank()) {
            _events.trySend(DictationEvent.NotHeard)
            return
        }
        Logger.d("Dictated ${text.length} characters", tag = "Dictation")
        val formatted = DictationFormatter.format(text)
        val field = fields.focusedField()
        val began = target
        val inserted = if (field != null && field == began) fields.insert(field, formatted) else null
        if (inserted == null) {
            clipboard.copy(formatted)
            _events.trySend(DictationEvent.Copied)
            return
        }
        receipt = inserted
        _events.trySend(DictationEvent.Inserted(preview = formatted.take(previewLength), canUndo = true))
    }

    companion object {
        /** The longest recording: the recognizer's own limit is the same, so it ends here at the latest. */
        const val maxDurationMs = 30_000L
        const val tickMs = 100L
        const val previewLength = 40
    }
}
