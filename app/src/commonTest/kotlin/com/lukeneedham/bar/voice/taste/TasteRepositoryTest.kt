package com.lukeneedham.bar.voice.taste

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class TasteRepositoryTest {

    private class MemoryStore(var taste: MusicTaste = MusicTaste()) : TasteStore {
        override suspend fun load() = taste

        override suspend fun save(taste: MusicTaste) {
            this.taste = taste
        }
    }

    private class FakeApi(
        var artists: TasteCall<List<String>> = TasteCall.Ok(listOf("Rosalía")),
        var tracks: TasteCall<List<TasteTrack>> = TasteCall.Ok(listOf(TasteTrack("spotify:track:1", "Despechá", "Rosalía"))),
        var recent: TasteCall<List<TasteTrack>> = TasteCall.Ok(emptyList()),
    ) : TasteApi {
        var calls = 0
        override suspend fun topArtists(): TasteCall<List<String>> = artists.also { calls++ }
        override suspend fun topTracks() = tracks
        override suspend fun recentTracks() = recent
        override suspend fun savedAmong(uris: List<String>): TasteCall<Set<String>> = TasteCall.Ok(emptySet())
    }

    private var clock = 100_000_000L

    private fun repository(store: TasteStore, api: TasteApi) = TasteRepository(store, api, TasteAge()) { clock }

    @Test
    fun aFetchKeepsTheListsAndMarksThemReady() = runTest {
        val store = MemoryStore()
        repository(store, FakeApi()).refresh()
        assertEquals(TasteStatus.Ready, store.taste.status)
        assertEquals(listOf("Rosalía"), store.taste.topArtists)
        assertEquals(clock, store.taste.fetchedAtMs)
    }

    @Test
    fun aMissingPermissionKeepsTheOldListsAndAsksForTheLogin() = runTest {
        val store = MemoryStore(MusicTaste(topArtists = listOf("Old"), status = TasteStatus.Ready, fetchedAtMs = 1))
        repository(store, FakeApi(artists = TasteCall.NeedsLogin)).refresh()
        assertEquals(TasteStatus.NeedsLogin, store.taste.status)
        assertEquals(listOf("Old"), store.taste.topArtists)
    }

    @Test
    fun aFailedFetchChangesNothingButTheTimeOfTheTry() = runTest {
        val store = MemoryStore(MusicTaste(topArtists = listOf("Old"), status = TasteStatus.Ready, fetchedAtMs = 1))
        repository(store, FakeApi(recent = TasteCall.Failed("HTTP 500"))).refresh()
        assertEquals(MusicTaste(topArtists = listOf("Old"), status = TasteStatus.Ready, fetchedAtMs = 1, attemptedAtMs = clock), store.taste)
    }

    @Test
    fun spotifyNotConnectedSavesNothing() = runTest {
        val store = MemoryStore()
        repository(store, FakeApi(artists = TasteCall.NotConnected)).refresh()
        assertEquals(MusicTaste(), store.taste)
    }

    @Test
    fun freshListsAreNotFetchedAgain() = runTest {
        val api = FakeApi()
        val repository = repository(MemoryStore(), api)
        repository.refreshIfStale()
        repository.refreshIfStale()
        assertEquals(1, api.calls)
    }
}
