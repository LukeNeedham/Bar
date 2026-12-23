package com.lukeneedham.bar.voice.bike

/**
 * One phrase of the command book ([phrase], as written there: "play {query}") that fitted the text. [rawSlot] is what the `{slot}` captured and
 * [slot] is that with the suffixes of the command dropped. [command] is what was built from it, or null when the slot was missing or could not be
 * read (a duration, a time), in which case the next phrase was tried.
 */
data class IntentAttempt(
    val action: CommandAction,
    val phrase: String,
    val rawSlot: String?,
    val slot: String?,
    val command: VoiceCommand?,
)
