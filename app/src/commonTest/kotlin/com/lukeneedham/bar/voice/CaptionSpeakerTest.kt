package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.CaptionBoard
import com.lukeneedham.bar.voice.bike.CaptionSpeaker
import com.lukeneedham.bar.voice.bike.Phrase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class CaptionSpeakerTest {

    private fun speakerOn(board: CaptionBoard) = CaptionSpeaker(board) { resource, args -> "${resource.key}:${args.joinToString()}" }

    @Test
    fun aPhraseIsWrittenWithItsArgumentsAndNothingIsSpoken() = runTest {
        val board = CaptionBoard(backgroundScope)

        speakerOn(board).say(Phrase.Sent, "Judith")

        assertEquals("${Phrase.Sent.resource.key}:Judith", board.text.value)
    }

    @Test
    fun plainTextIsWrittenAsItIs() = runTest {
        val board = CaptionBoard(backgroundScope)

        speakerOn(board).speakText("It is ten past four.")

        assertEquals("It is ten past four.", board.text.value)
    }

    @Test
    fun blankTextLeavesTheBarAsItWas() = runTest {
        val board = CaptionBoard(backgroundScope)
        board.show("Note saved.")

        speakerOn(board).speakText("  ")

        assertEquals("Note saved.", board.text.value)
    }

    @Test
    fun stoppingTakesTheCaptionAway() = runTest {
        val board = CaptionBoard(backgroundScope)
        val speaker = speakerOn(board)
        speaker.speakText("Sending.")

        speaker.stop()

        assertNull(board.text.value)
    }
}
