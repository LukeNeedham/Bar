package com.lukeneedham.bar.voice.bike

/**
 * How a transcript was understood, step by step. [normalized] is the transcript in lower case without punctuation, [politeRemoved] are the words
 * ("please") cut off its start and end, leaving [text]. [attempts] are the phrases of the command book that fitted [text], in the order they were
 * tried; the last one is the one that gave [command], unless none did and the language model gets the transcript.
 */
data class IntentTrace(
    val transcript: String,
    val normalized: String,
    val politeRemoved: List<String>,
    val text: String,
    val attempts: List<IntentAttempt>,
    val command: VoiceCommand,
)
