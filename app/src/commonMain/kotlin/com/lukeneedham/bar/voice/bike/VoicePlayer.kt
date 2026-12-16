package com.lukeneedham.bar.voice.bike

interface VoicePlayer {
    /** Plays the file to the end. */
    suspend fun play(filePath: String)

    fun stop()
}
