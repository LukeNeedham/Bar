package com.lukeneedham.bar.voice.bike

/**
 * How a transcript was understood, step by step. [normalized] is the transcript in lower case without punctuation, [politeRemoved] are the words
 * ("please") cut off its start and end, leaving [text]. [attempts] are the phrases of the command book that fitted [text], in the order they were
 * tried; the last one is the one that gave the command, unless none did and the [result] is [IntentResult.NoMatch].
 */
data class IntentTrace(
    val transcript: String,
    val normalized: String,
    val politeRemoved: List<String>,
    val text: String,
    val attempts: List<IntentAttempt>,
    val result: IntentResult,
) {
    /** The command that was understood, or null when no command matched. */
    val command: VoiceCommand? get() = (result as? IntentResult.Matched)?.command
}
