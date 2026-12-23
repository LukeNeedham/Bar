package com.lukeneedham.bar.voice.songs

import com.lukeneedham.bar.voice.BikeModeTestRig
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class SongRankingExplainerTest {

    @Test
    fun itKeepsTheScoresAndTheDecisionAndPlaysNothing() = runTest {
        val music = BikeModeTestRig.FakeMusic()
        val right = SongCandidate("spotify:track:1", "Stand by Me", "Ben E. King")
        music.candidates = listOf(SongCandidate("spotify:track:2", "Ben", "Michael Jackson"), right)

        val report = SongRankingExplainer(music, SongRanker()).explain("stand by me by ben e king")

        assertIs<SongRankingReport.Found>(report)
        assertEquals(right, report.ranked.first().candidate)
        assertEquals(SongMatch.Confident(right), report.match)
        assertEquals(listOf("search stand by me by ben e king"), music.calls)
    }
}
