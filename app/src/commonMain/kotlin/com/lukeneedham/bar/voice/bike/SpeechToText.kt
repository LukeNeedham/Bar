package com.lukeneedham.bar.voice.bike

/** On-device speech recognition from the headset microphone. */
interface SpeechToText {
    /** Starts listening. [awaitResult] then returns the transcript. [hints] are words to expect, which the engines that take them use. */
    fun start(hints: List<String> = emptyList())

    /** The transcript, or null when nothing was understood. Returns when recognition has ended, by [stopListening] or by itself. */
    suspend fun awaitResult(): String?

    /** Ends the speech so far and lets [awaitResult] return. */
    fun stopListening()

    fun cancel()
}
