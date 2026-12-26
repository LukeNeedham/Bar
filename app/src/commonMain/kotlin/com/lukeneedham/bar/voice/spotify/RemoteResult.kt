package com.lukeneedham.bar.voice.spotify

/** What came of one [SpotifyRemote.play]. */
sealed interface RemoteResult {
    /** The Spotify app accepted the play request. [canPlayOnDemand] is what its capabilities said (true needs Premium); null when they could not be read. */
    data class Played(val connectMillis: Long, val canPlayOnDemand: Boolean?) : RemoteResult

    /** It failed at [stage] (`setup`, `connect` or `play`) with [errorClass] (the exception's class name) and [message]. */
    data class Failed(val stage: String, val errorClass: String, val message: String) : RemoteResult
}
