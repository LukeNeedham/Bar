package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.CaptionBoard
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class CaptionBoardTest {

    @Test
    fun aCaptionShowsAtOnceAndGoesWhenItsTimeIsUp() = runTest {
        val board = CaptionBoard(backgroundScope)
        assertNull(board.text.value)

        board.show("Note saved.")
        assertEquals("Note saved.", board.text.value)

        advanceTimeBy(CaptionBoard.holdMillis("Note saved.") - 1)
        runCurrent()
        assertEquals("Note saved.", board.text.value)

        advanceTimeBy(1)
        runCurrent()
        assertNull(board.text.value)
    }

    @Test
    fun aNewerCaptionReplacesTheOlderAndStartsItsOwnTime() = runTest {
        val board = CaptionBoard(backgroundScope)
        board.show("Sending.")
        advanceTimeBy(CaptionBoard.holdMillis("Sending.") - 10)
        runCurrent()

        board.show("Sent to Judith.")
        assertEquals("Sent to Judith.", board.text.value)

        // The time of the older one is over, and it must not take the newer caption with it
        advanceTimeBy(20)
        runCurrent()
        assertEquals("Sent to Judith.", board.text.value)

        advanceTimeBy(CaptionBoard.holdMillis("Sent to Judith."))
        runCurrent()
        assertNull(board.text.value)
    }

    @Test
    fun clearTakesItAwayAtOnceAndItsOldTimeDoesNotTouchTheNextCaption() = runTest {
        val board = CaptionBoard(backgroundScope)
        board.show("Cancelled.")
        advanceTimeBy(1_000)
        board.clear()
        assertNull(board.text.value)

        board.show("Note saved.")
        advanceTimeBy(CaptionBoard.holdMillis("Cancelled.") - 1_000 + 10)
        runCurrent()
        assertEquals("Note saved.", board.text.value)
    }

    @Test
    fun theTimeGrowsWithTheTextButIsCapped() {
        val short = CaptionBoard.holdMillis("Sent.")
        val longer = CaptionBoard.holdMillis("I could not send it through Signal.")
        val huge = CaptionBoard.holdMillis("word ".repeat(500))

        assert(short < longer) { "A longer text is held for longer: $short, $longer" }
        assertEquals(8_000L, huge)
    }
}
