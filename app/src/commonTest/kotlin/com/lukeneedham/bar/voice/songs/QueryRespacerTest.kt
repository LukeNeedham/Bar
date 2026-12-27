package com.lukeneedham.bar.voice.songs

import com.lukeneedham.bar.voice.taste.MusicTaste
import com.lukeneedham.bar.voice.taste.TasteStatus
import com.lukeneedham.bar.voice.taste.TasteTrack
import kotlin.test.Test
import kotlin.test.assertEquals

class QueryRespacerTest {

    private val respacer = QueryRespacer(TitleNormalizer())

    private val taste = MusicTaste(
        topArtists = listOf("Bring Me the Horizon", "Rosalía", "Blackpink"),
        recentTracks = listOf(TasteTrack("spotify:track:1", "Dog Days Are Over", "Florence + The Machine"), TasteTrack("spotify:track:2", "Odio (feat. Drake)", "Romeo Santos")),
        status = TasteStatus.Ready,
    )

    @Test
    fun aKnownNameWrittenAsOneWordGetsItsSpacesBack() {
        assertEquals("play Bring Me the Horizon", respacer.respace("play BringMeTheHorizon", taste))
    }

    @Test
    fun aKnownTitleWrittenAsOneWordToo() {
        assertEquals("Dog Days Are Over by florence", respacer.respace("dogdaysareover by florence", taste))
    }

    @Test
    fun aQueryThatHoldsNoSuchWordIsReturnedAsItWas() {
        assertEquals("play stand by me", respacer.respace("play stand by me", taste))
        // A name of one word has no spaces to put back
        assertEquals("play blackpink", respacer.respace("play blackpink", taste))
    }

    @Test
    fun withoutTheMusicNothingChanges() {
        assertEquals("play BringMeTheHorizon", respacer.respace("play BringMeTheHorizon", MusicTaste()))
        assertEquals("play BringMeTheHorizon", respacer.respace("play BringMeTheHorizon", taste.copy(status = TasteStatus.NeedsLogin)))
    }
}
