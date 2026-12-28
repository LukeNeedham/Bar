package com.lukeneedham.bar.voice.songs

import com.lukeneedham.bar.voice.taste.FakeTasteSource
import com.lukeneedham.bar.voice.taste.MusicTaste
import com.lukeneedham.bar.voice.taste.TasteStatus
import com.lukeneedham.bar.voice.taste.TasteTrack
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class RandomSongPickerTest {

    private fun track(id: Int) = TasteTrack("spotify:track:$id", "Song $id", "Artist $id")

    @Test
    fun aSongOfTheRecentListeningIsPicked() = runTest {
        val recent = (1..5).map { track(it) }
        val picker = RandomSongPicker(FakeTasteSource(MusicTaste(recentTracks = recent, topTracks = listOf(track(99)), status = TasteStatus.Ready)), Random(1))
        repeat(20) { assertTrue(picker.pick()!!.uri in recent.map { it.uri }) }
    }

    @Test
    fun theTopSongsAreUsedWhenNothingWasPlayedLately() = runTest {
        val picker = RandomSongPicker(FakeTasteSource(MusicTaste(topTracks = listOf(track(7)), status = TasteStatus.Ready)), Random(1))
        assertEquals("spotify:track:7", picker.pick()!!.uri)
    }

    @Test
    fun theSameSongIsNotPickedTwiceInARowWhenThereIsAnother() = runTest {
        val picker = RandomSongPicker(FakeTasteSource(MusicTaste(recentTracks = listOf(track(1), track(2)), status = TasteStatus.Ready)), Random(3))
        var last = picker.pick()!!.uri
        repeat(20) {
            val next = picker.pick()!!.uri
            assertNotEquals(last, next)
            last = next
        }
    }

    @Test
    fun aRepeatedUriIsOneChoice() = runTest {
        val picker = RandomSongPicker(FakeTasteSource(MusicTaste(recentTracks = listOf(track(1), track(1)), status = TasteStatus.Ready)), Random(1))
        assertEquals("spotify:track:1", picker.pick()!!.uri)
        assertEquals("spotify:track:1", picker.pick()!!.uri)
    }

    @Test
    fun nothingKnownPicksNothing() = runTest {
        assertNull(RandomSongPicker(FakeTasteSource(), Random(1)).pick())
    }
}
