package com.lukeneedham.bar.voice.bike

/** What the parser made of a transcript: one of the fixed commands of the command book, or nothing. There is no default command. */
sealed interface IntentResult {
    /** The transcript is [command]. */
    data class Matched(val command: VoiceCommand) : IntentResult

    /** No command of the command book fits [transcript]: nothing is carried out and nothing is sent to the language model. */
    data class NoMatch(val transcript: String) : IntentResult
}
