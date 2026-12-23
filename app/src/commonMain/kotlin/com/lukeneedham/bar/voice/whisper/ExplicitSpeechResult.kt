package com.lukeneedham.bar.voice.whisper

/** What one listening of [ExplicitSpeechToText] came to. */
sealed interface ExplicitSpeechResult {
    data class Text(val text: String) : ExplicitSpeechResult

    /** The engine worked and heard nothing. */
    data object NothingHeard : ExplicitSpeechResult

    /** The chosen engine could not do it (no key, offline, an error answer, no on-device recognizer). [reason] says why. */
    data class Error(val reason: String) : ExplicitSpeechResult
}
