package com.lukeneedham.bar.voice.taste

import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * Keeps the user's top artists, top tracks and recent tracks, fetched in the background (when the app starts and about once a day) and
 * read from the store everywhere else. A fetch that fails or is refused leaves the old lists as they were: playing never depends on it.
 */
class TasteRepository(
    private val store: TasteStore,
    private val api: TasteApi,
    private val age: TasteAge,
    @OptIn(ExperimentalTime::class)
    private val now: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : TasteSource {
    private val lock = Mutex()

    override suspend fun current(): MusicTaste = store.load()

    override suspend fun refreshIfStale() {
        if (age.isStale(store.load(), now())) refresh()
    }

    override suspend fun refresh() = lock.withLock {
        val old = store.load()
        val artists = api.topArtists()
        val tracks = api.topTracks()
        val recent = api.recentTracks()
        val calls = listOf(artists, tracks, recent)
        when {
            calls.any { it is TasteCall.NotConnected } -> Unit
            calls.any { it is TasteCall.NeedsLogin } -> {
                Logger.w("Spotify has not given Bar the permission to read the user's music: log in again", tag = "Taste")
                store.save(old.copy(status = TasteStatus.NeedsLogin, attemptedAtMs = now()))
            }
            calls.any { it is TasteCall.Failed } -> {
                Logger.w("The user's music could not be fetched: ${calls.filterIsInstance<TasteCall.Failed>().first().reason}", tag = "Taste")
                store.save(old.copy(attemptedAtMs = now()))
            }
            else -> store.save(
                MusicTaste(
                    topArtists = (artists as TasteCall.Ok).value,
                    topTracks = (tracks as TasteCall.Ok).value,
                    recentTracks = (recent as TasteCall.Ok).value,
                    status = TasteStatus.Ready,
                    fetchedAtMs = now(),
                    attemptedAtMs = now(),
                ),
            )
        }
    }

    override suspend fun markNeedsLogin() = lock.withLock {
        val old = store.load()
        if (old.status != TasteStatus.NeedsLogin) store.save(old.copy(status = TasteStatus.NeedsLogin, attemptedAtMs = now()))
    }
}
