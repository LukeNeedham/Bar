package com.lukeneedham.bar.voice.taste

/** A [TasteSource] in memory, for the tests. */
class FakeTasteSource(var taste: MusicTaste = MusicTaste()) : TasteSource {
    var refreshes = 0
    var staleRefreshes = 0

    override suspend fun current() = taste

    override suspend fun refreshIfStale() {
        staleRefreshes++
    }

    override suspend fun refresh() {
        refreshes++
    }

    override suspend fun markNeedsLogin() {
        taste = taste.copy(status = TasteStatus.NeedsLogin)
    }
}
