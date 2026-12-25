package com.lukeneedham.bar.voice

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TapGuardTest {

    private var now = 10_000L
    private val guard = TapGuard({ now }, guardMillis = 500)

    @Test
    fun theFirstTapCounts() {
        assertTrue(guard.accept())
    }

    @Test
    fun aSecondTapRightAfterIsTheSameTap() {
        assertTrue(guard.accept())
        now += 499
        assertFalse(guard.accept())
    }

    @Test
    fun aTapAfterTheTimeCountsAgain() {
        assertTrue(guard.accept())
        now += 500
        assertTrue(guard.accept())
    }

    @Test
    fun aTapThatWasTurnedAwayDoesNotStartTheTimeAgain() {
        assertTrue(guard.accept())
        now += 300
        assertFalse(guard.accept())
        // 600 ms after the tap that counted, only 300 after the one that did not
        now += 300
        assertTrue(guard.accept())
    }
}
