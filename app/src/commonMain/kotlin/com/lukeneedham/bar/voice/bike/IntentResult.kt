package com.lukeneedham.bar.voice.bike

/** What the parser made of a transcript: one of the fixed commands of the command book, or nothing. */
sealed interface IntentResult {
    /** The transcript is [command]. */
    data class Matched(val command: VoiceCommand) : IntentResult

    /** No command of the command book fits [transcript]. The parser does nothing more: the caller sends it to the language model, which calls a tool or answers (see [VoiceCommand.Unmatched]). */
    data class NoMatch(val transcript: String) : IntentResult
}
