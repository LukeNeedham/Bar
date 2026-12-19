package com.lukeneedham.bar.voice.dictation

/** One-off things the chip says, never part of the state. */
sealed interface DictationEvent {
    /** Listening began: a haptic tick. */
    data object Started : DictationEvent

    /** The text went into the field. [preview] is its start; [canUndo] whether it can be taken back. */
    data class Inserted(val preview: String, val canUndo: Boolean) : DictationEvent

    /** The text could not go into a field, or the field is no longer the one dictation began in: it is on the clipboard. */
    data object Copied : DictationEvent

    /** Nothing was heard, or the recognizer failed. */
    data object NotHeard : DictationEvent
}
