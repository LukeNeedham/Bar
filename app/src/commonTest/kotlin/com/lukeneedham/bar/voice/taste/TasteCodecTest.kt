package com.lukeneedham.bar.voice.taste

import kotlin.test.Test
import kotlin.test.assertEquals

class TasteCodecTest {

    @Test
    fun theCodecKeepsTheListsAndNotTheLibraryOfASearch() {
        val taste = MusicTaste(
            topArtists = listOf("Rosalía"),
            recentTracks = listOf(TasteTrack("spotify:track:1", "Despechá", "Rosalía")),
            status = TasteStatus.Ready,
            fetchedAtMs = 5,
            libraryUris = setOf("spotify:track:1"),
        )
        assertEquals(taste.copy(libraryUris = emptySet()), TasteCodec.decode(TasteCodec.encode(taste)))
    }

    @Test
    fun textThatCannotBeReadIsAnEmptyMusic() {
        assertEquals(MusicTaste(), TasteCodec.decode("{not json"))
        assertEquals(MusicTaste(), TasteCodec.decode(null))
    }
}
