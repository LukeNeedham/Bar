package com.lukeneedham.bar.voice.spotify

/** The tokens of the signed in Spotify account. Empty when not connected. */
data class SpotifyAuth(
    val accessToken: String = "",
    val refreshToken: String = "",
    val expiresAtMs: Long = 0,
)
