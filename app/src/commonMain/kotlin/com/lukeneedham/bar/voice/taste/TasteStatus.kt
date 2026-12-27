package com.lukeneedham.bar.voice.taste

/** What is known about the user's music. */
enum class TasteStatus {
    /** Nothing fetched yet (or Spotify is not connected). */
    Empty,

    /** The lists are there. */
    Ready,

    /** The token on the phone lacks the permissions to read the user's music: the user has to log in to Spotify once more. */
    NeedsLogin,
}
