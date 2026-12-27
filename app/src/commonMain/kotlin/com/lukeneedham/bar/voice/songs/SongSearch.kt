package com.lukeneedham.bar.voice.songs

import com.lukeneedham.bar.voice.taste.MusicTaste

/** What came of searching the music app for what the rider said. */
sealed interface SongSearch {
    /** Spotify is not connected in the settings yet. */
    data object NotConnected : SongSearch

    /** Spotify could not be reached, or answered with an error. [reason] says which, for the log and the voice test page ("HTTP 429"). */
    data class Failed(val reason: String) : SongSearch

    /** [taste] is the user's own music, for the bonus of the ranking: empty when it is not known (nothing fetched, or the permission is missing). */
    data class Found(val candidates: List<SongCandidate>, val taste: MusicTaste = MusicTaste()) : SongSearch
}
