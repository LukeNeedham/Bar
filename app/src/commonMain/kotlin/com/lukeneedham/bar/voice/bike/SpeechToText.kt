package com.lukeneedham.bar.voice.bike

/** On-device speech recognition from the headset microphone. */
interface SpeechToText {
    /** Starts listening. [awaitResult] then returns the transcript. */
    fun start()

    /** The transcript, or null when nothing was understood. Returns when recognition has ended, by [stopListening] or by itself. */
    suspend fun awaitResult(): String?

    /** Ends the speech so far and lets [awaitResult] return. */
    fun stopListening()

    fun cancel()
}
