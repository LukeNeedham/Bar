package com.lukeneedham.bar.voice.songs

import com.lukeneedham.bar.voice.bike.MusicController

/** Searches and ranks a play query exactly as playing it does, and keeps the scores. Plays nothing. */
class SongRankingExplainer(
    private val music: MusicController,
    private val ranker: SongRanker,
) {

    suspend fun explain(query: String, kind: MusicKind = MusicKind.Any): SongRankingReport = when (val search = music.searchSongs(query, kind)) {
        SongSearch.NotConnected -> SongRankingReport.NotConnected
        is SongSearch.Failed -> SongRankingReport.Failed(search.reason)
        is SongSearch.Found -> SongRankingReport.Found(
            ranked = ranker.rank(query, search.candidates, search.taste),
            match = ranker.match(query, search.candidates, search.taste),
        )
    }
}
