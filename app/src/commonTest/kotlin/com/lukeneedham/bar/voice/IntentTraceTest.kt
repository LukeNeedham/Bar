package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.CommandAction
import com.lukeneedham.bar.voice.bike.IntentParser
import com.lukeneedham.bar.voice.bike.IntentResult
import com.lukeneedham.bar.voice.bike.VoiceCommand
import com.lukeneedham.bar.voice.bike.VoiceCommandParameters
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IntentTraceTest {

    private val parser = IntentParser()

    @Test
    fun theTraceShowsWhatWasCleanedAndHowTheSlotWasFilled() {
        val trace = parser.explain("Please play Daft Punk.")
        assertEquals("Please play Daft Punk.", trace.transcript)
        assertEquals("please play daft punk", trace.normalized)
        assertEquals(listOf("please"), trace.politeRemoved)
        assertEquals("play daft punk", trace.text)
        val attempt = trace.attempts.last()
        assertEquals(CommandAction.playSong, attempt.action)
        assertEquals("daft punk", attempt.rawSlot)
        assertEquals(VoiceCommand.PlaySong("daft punk"), attempt.command)
        assertEquals(VoiceCommand.PlaySong("daft punk"), trace.command)
    }

    @Test
    fun aSlotThatCannotBeReadIsShownAsRejected() {
        val trace = parser.explain("set a timer for banana")
        assertTrue(trace.attempts.isNotEmpty())
        assertNull(trace.attempts.last().command)
        assertEquals(IntentResult.NoMatch("set a timer for banana"), trace.result)
    }

    @Test
    fun aPhraseOfNoCommandHasNoAttempts() {
        val trace = parser.explain("what is the weather like")
        assertTrue(trace.attempts.isEmpty())
        assertEquals(IntentResult.NoMatch("what is the weather like"), trace.result)
    }

    @Test
    fun parseGivesTheCommandOfTheTrace() {
        for (text in listOf("pause the music", "set a timer for 5 minutes", "turn the volume way up", "nonsense words")) {
            assertEquals(parser.explain(text).result, parser.parse(text))
        }
    }

    @Test
    fun theParametersOfACommandAreListed() {
        val parameters = VoiceCommandParameters()
        assertEquals(listOf("seconds" to "300"), parameters.of(parser.explain("set a timer for 5 minutes").command!!))
        assertEquals(listOf("destination" to "home"), parameters.of(parser.explain("take me to home").command!!))
        assertTrue(parameters.of(parser.explain("pause the music").command!!).isEmpty())
        assertNotNull(parameters.of(parser.explain("set an alarm for 7").command!!).singleOrNull { it.first == "hour" })
    }
}
