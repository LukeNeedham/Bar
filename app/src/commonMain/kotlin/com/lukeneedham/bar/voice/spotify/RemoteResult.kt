package com.lukeneedham.bar.voice.spotify

/** What came of one [SpotifyRemote] call. */
sealed interface RemoteResult {
    /** The Spotify app accepted the play request. [canPlayOnDemand] is what its capabilities said (true needs Premium); null when they could not be read. */
    data class Played(val connectMillis: Long, val canPlayOnDemand: Boolean?) : RemoteResult

    /** Bar connected to the Spotify app, so it is allowed to control it. Nothing was played. */
    data class Connected(val connectMillis: Long) : RemoteResult

    /** It failed at [stage] (`setup`, `connect` or `play`) with [errorClass] (the exception's class name) and [message]. */
    data class Failed(val stage: String, val errorClass: String, val message: String) : RemoteResult {
        /** Spotify has not allowed Bar yet: the Spotify app has to be in front while the user taps Allow, once. */
        val isNotAllowed: Boolean get() = errorClass.endsWith("UserNotAuthorizedException")

        /** One line for a log or the voice test page. */
        val reason: String
            get() = if (isNotAllowed) {
                "Spotify has not allowed Bar yet: open Spotify, then allow Bar in the Spotify settings of Bar"
            } else {
                "Spotify App Remote failed at $stage: ${errorClass.substringAfterLast('.')}: $message"
            }
    }
}
