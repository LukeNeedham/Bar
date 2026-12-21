package com.lukeneedham.bar.voice.dictation

/** One-off things that happen, never part of the state. */
sealed interface DictationEvent {
    /** Listening began: a haptic tick. */
    data object Started : DictationEvent

    /** The text went into the field: a haptic tick. */
    data object Inserted : DictationEvent

    /** The text could not go into a field, or the field is no longer the one dictation began in: it is on the clipboard. */
    data object Copied : DictationEvent

    /** Nothing was heard, or the recognizer failed. */
    data object NotHeard : DictationEvent
}
