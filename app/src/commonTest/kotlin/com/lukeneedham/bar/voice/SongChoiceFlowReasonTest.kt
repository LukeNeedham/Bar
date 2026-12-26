package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.PlayResult
import com.lukeneedham.bar.voice.bike.SongChoiceFlow
import com.lukeneedham.bar.voice.bike.SongChoiceParser
import com.lukeneedham.bar.voice.songs.SongRanker
import com.lukeneedham.bar.voice.songs.SongSearch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class SongChoiceFlowReasonTest {
    @Test
    fun aFailedSearchTellsWhyInTheResult() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.music.searchAnswer = SongSearch.Failed("HTTP 403 Forbidden")
        val songs = SongChoiceFlow(rig.music, rig.speaker, rig.focus, SongRanker(), SongChoiceParser())

        assertEquals(PlayResult.Failed("The search failed: HTTP 403 Forbidden"), songs.play("dog days are over"))
    }
}
