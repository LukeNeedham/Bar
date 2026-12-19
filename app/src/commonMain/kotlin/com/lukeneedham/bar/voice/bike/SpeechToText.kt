package com.lukeneedham.bar.voice.bike

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/** On-device speech recognition from the headset microphone. */
interface SpeechToText {
    /** Starts listening. [awaitResult] then returns the transcript. */
    fun start()

    /** The transcript, or null when nothing was understood. Returns when recognition has ended, by [stopListening] or by itself. */
    suspend fun awaitResult(): String?

    /** Ends the speech so far and lets [awaitResult] return. */
    fun stopListening()

    fun cancel()

    /** How loud the voice is while listening, from 0 to 1, for a level meter. Engines that cannot tell have none. */
    val level: Flow<Float> get() = emptyFlow()
}
