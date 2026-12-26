package com.lukeneedham.bar.voice.spotify

/**
 * Spotify's App Remote: a library inside Bar that talks to the installed Spotify app (no web). A probe, not the final integration: it only
 * plays a track, to find out whether that works while the Spotify app is not running and while Bar is in the background.
 */
interface SpotifyRemote {
    /** Connects to the Spotify app, plays [uri] (a `spotify:track:...` uri) and disconnects. Never throws: a failure is the result. */
    suspend fun play(uri: String): RemoteResult
}
