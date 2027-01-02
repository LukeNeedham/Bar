package com.lukeneedham.bar.voice.bike

import com.lukeneedham.bar.voice.songs.MusicKind
import com.lukeneedham.bar.voice.songs.SongCandidate
import com.lukeneedham.bar.voice.songs.SongSearch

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

    /** Searches [query] (only for what [kind] names) and returns the candidates, in the order of the music app. Nothing plays. */
    suspend fun searchSongs(query: String, kind: MusicKind = MusicKind.Any): SongSearch

    /** Starts playing [candidate], without opening the music app. */
    suspend fun play(candidate: SongCandidate): PlayResult
}
