package com.lukeneedham.bar.voice.songs

/** How a play query was searched and ranked, to show it. Nothing was played. */
sealed interface SongRankingReport {
    /** Spotify is not connected in the settings yet. */
    data object NotConnected : SongRankingReport

    /** Spotify could not be reached, or answered with an error: [reason] says which. */
    data class Failed(val reason: String) : SongRankingReport

    /** [ranked] is every distinct result with its score, best first, and [match] is what Bar does with it. */
    data class Found(val ranked: List<SongRanker.Scored>, val match: SongMatch) : SongRankingReport
}
