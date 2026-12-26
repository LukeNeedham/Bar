package com.lukeneedham.bar.voice.bike

/** What came of asking the music app to play a search. */
sealed interface PlayResult {
    data object Playing : PlayResult

    /** Spotify is not connected in the settings yet. */
    data object NotConnected : PlayResult

    /** Nothing found, no device to play on, a refusal, or Spotify could not be reached: [reason] says which, for the logs and the voice test page. */
    data class Failed(val reason: String) : PlayResult

    /** Bar is not sure which song was meant and asked the rider, who is to answer next. */
    data object Asked : PlayResult
}
