package com.lukeneedham.bar.voice.spotify

/**
 * Spotify's App Remote: a library inside Bar that talks to the installed Spotify app (no web). It is the only way Bar plays music, and it
 * starts the Spotify app by itself when it is not running. The first connect needs the user to allow Bar, with the Spotify app in front:
 * see docs/spotify-app-remote.md.
 */
interface SpotifyRemote {
    /** Connects to the Spotify app and disconnects again, to find out whether Bar is allowed to control it (and to ask, the first time). Never throws. */
    suspend fun connect(): RemoteResult

    /** Connects to the Spotify app, plays [uri] (a `spotify:track:...` or `spotify:artist:...` uri) and disconnects. Never throws: a failure is the result. */
    suspend fun play(uri: String): RemoteResult
}
