package com.lukeneedham.bar.voice.ui

import com.lukeneedham.bar.voice.spotify.RemoteResult

/** The Spotify App Remote probe: a button plays a fixed track through the SDK, now or after a countdown, and the exact result is shown. */
data class SpotifyProbeUiState(
    val phase: SpotifyProbePhase = SpotifyProbePhase.Idle,
    /** While [phase] is [SpotifyProbePhase.Waiting]: the seconds left. */
    val secondsLeft: Int = 0,
    /** What the last play came to; null before the first. */
    val result: RemoteResult? = null,
)
