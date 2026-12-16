package com.lukeneedham.bar.voice.bike

/** Understands the few words said after a voice message was recorded. */
class ConfirmationParser {

    fun parse(transcript: String): ConfirmationAnswer {
        val text = transcript.lowercase()
        return when {
            cancelWords.any { it in text } -> ConfirmationAnswer.Cancel
            rerecordWords.any { it in text } -> ConfirmationAnswer.Rerecord
            hearWords.any { it in text } -> ConfirmationAnswer.Hear
            sendWords.any { it in text } -> ConfirmationAnswer.Send
            else -> ConfirmationAnswer.Unknown
        }
    }

    private companion object {
        val cancelWords = listOf("cancel", "delete", "discard", "never mind", "don't", "do not")
        val rerecordWords = listOf("again", "re-record", "rerecord", "redo", "record it")
        val hearWords = listOf("hear", "listen", "play")
        val sendWords = listOf("send", "yes", "yeah", "go ahead")
    }
}
