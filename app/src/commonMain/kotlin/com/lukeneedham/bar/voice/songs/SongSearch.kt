package com.lukeneedham.bar.voice.songs

/** What came of searching the music app for what the rider said. */
sealed interface SongSearch {
    /** Spotify is not connected in the settings yet. */
    data object NotConnected : SongSearch

    /** Spotify could not be reached, or answered with an error. [reason] says which, for the log and the voice test page ("HTTP 429"). */
    data class Failed(val reason: String) : SongSearch

    data class Found(val candidates: List<SongCandidate>) : SongSearch
}
