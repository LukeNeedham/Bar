package com.lukeneedham.bar.voice.taste

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TasteAgeTest {

    private val age = TasteAge()
    private val hour = 60L * 60 * 1000

    @Test
    fun listsThatAreAFewHoursOldAreKept() {
        val taste = MusicTaste(status = TasteStatus.Ready, fetchedAtMs = 0, attemptedAtMs = 0)
        assertFalse(age.isStale(taste, 5 * hour))
    }

    @Test
    fun listsAboutADayOldAreFetchedAgain() {
        val taste = MusicTaste(status = TasteStatus.Ready, fetchedAtMs = 0, attemptedAtMs = 0)
        assertTrue(age.isStale(taste, 21 * hour))
    }

    @Test
    fun nothingFetchedYetIsFetchedAtOnce() {
        assertTrue(age.isStale(MusicTaste(), nowMs = TasteAge.retryAfterMs))
    }

    @Test
    fun aRefusedFetchIsNotTriedAtEveryListening() {
        val refused = MusicTaste(status = TasteStatus.NeedsLogin, attemptedAtMs = 1000)
        assertFalse(age.isStale(refused, 1000 + TasteAge.retryAfterMs - 1))
        assertTrue(age.isStale(refused, 1000 + TasteAge.retryAfterMs))
    }
}
