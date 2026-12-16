package com.lukeneedham.bar.voice.spotify

/** Signing in to Spotify, which happens in the browser. */
interface SpotifyAccount {
    /** Opens the Spotify sign in. False when it cannot start (no client ID, no browser). */
    fun startLogin(clientId: String): Boolean

    suspend fun isConnected(): Boolean
}
