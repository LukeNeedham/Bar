package com.lukeneedham.bar.voice.tts

/** Plays the audio of a cloud voice. */
interface AudioClipPlayer {
    /** Plays the clip to its end, after the send sound. False when it could not be played. */
    suspend fun play(audio: SynthesisResult.Audio): Boolean

    /** Cuts the clip off at once. */
    fun stop()
}
