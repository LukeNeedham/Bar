package com.lukeneedham.bar.voice.ui

/** Where the Spotify App Remote probe of the voice test page is. */
enum class SpotifyProbePhase {
    Idle,

    /** Counting down to the play, so that Bar can be put in the background or Spotify closed first. */
    Waiting,

    /** Connecting to the Spotify app and playing. */
    Playing,
}
