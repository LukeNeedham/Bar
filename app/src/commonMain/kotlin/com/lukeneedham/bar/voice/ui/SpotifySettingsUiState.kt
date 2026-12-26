package com.lukeneedham.bar.voice.ui

/** The Spotify settings: the client ID, whether the Web API (search) is signed in, and the check that Spotify lets Bar control it (what plays every song). */
data class SpotifySettingsUiState(
    val clientId: String = "",
    val isConnected: Boolean = false,
    val remote: SpotifyProbeUiState = SpotifyProbeUiState(),
)
