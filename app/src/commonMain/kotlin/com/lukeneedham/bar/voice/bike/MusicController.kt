package com.lukeneedham.bar.voice.bike

/** The music app (Spotify, or whichever session is active). */
interface MusicController {
    fun pause()
    fun resume()

    fun skipToNext()

    /** Always goes to the song before, never back to the start of the current one (which most players do after a few seconds). */
    suspend fun skipToPrevious()

    /** Jumps back to the start of the current song. Never changes the song. */
    fun restartTrack()

    /** Raises or lowers the volume by [steps] of the phone's volume steps. */
    fun volumeUp(steps: Int)
    fun volumeDown(steps: Int)

    /** What a press of the play/pause button does: pause if it plays, play if not. */
    fun togglePlayPause()

    /** Searches [query] and starts playing the best match, without opening the music app. */
    suspend fun playFromSearch(query: String): PlayResult
}
