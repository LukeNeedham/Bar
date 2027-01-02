package com.lukeneedham.bar.voice.ui

import com.lukeneedham.bar.voice.taste.TasteStatus

/** The Spotify settings: the client ID, whether the Web API (search) is signed in, and the check that Spotify lets Bar control it (what plays every song). */
data class SpotifySettingsUiState(
    val clientId: String = "",
    val isConnected: Boolean = false,
    /** Whether Bar can read the user's own music (the extra permissions of the login): see [TasteStatus.NeedsLogin]. */
    val music: TasteStatus = TasteStatus.Empty,
    val remote: SpotifyProbeUiState = SpotifyProbeUiState(),
)
