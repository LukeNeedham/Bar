package com.lukeneedham.bar.voice.bike

/** What came of asking the music app to play a search. */
enum class PlayResult {
    Playing,

    /** Spotify is not connected in the settings yet. */
    NotConnected,

    /** Nothing found, no device to play on, or Spotify could not be reached. */
    Failed,

    /** Bar is not sure which song was meant and asked the rider, who is to answer next. */
    Asked,
}
