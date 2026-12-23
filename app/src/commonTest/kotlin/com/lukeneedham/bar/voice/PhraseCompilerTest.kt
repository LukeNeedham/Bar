package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.CommandBookDto
import com.lukeneedham.bar.voice.bike.CommandDefinitions
import com.lukeneedham.bar.voice.bike.IntentParser
import com.lukeneedham.bar.voice.bike.IntentResult
import com.lukeneedham.bar.voice.bike.PhraseCompiler
import com.lukeneedham.bar.voice.bike.VoiceCommand
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PhraseCompilerTest {

    private val compiler = PhraseCompiler()

    private fun matches(phrase: String, text: String) = compiler.compile(phrase).matchEntire(" $text") != null

    @Test
    fun requiredAndOptionalWords() {
        assertTrue(matches("[please] pause [the] music", "pause music"))
        assertTrue(matches("[please] pause [the] music", "please pause the music"))
        assertFalse(matches("[please] pause [the] music", "please music"))
        assertFalse(matches("pause", "pause now"))
    }

    @Test
    fun choices() {
        assertTrue(matches("(skip|next) [song|track]", "skip"))
        assertTrue(matches("(skip|next) [song|track]", "next track"))
        assertTrue(matches("[play|go to] next", "go to next"))
        assertFalse(matches("(skip|next)", "previous"))
    }

    @Test
    fun aSlotCapturesTheRestOfTheWords() {
        val match = compiler.compile("play {query}").matchEntire(" play one more time")
        assertEquals("one more time", match?.groupValues?.get(1))
        assertFalse(matches("play {query}", "play"))
    }

    @Test
    fun theBundledCommandBookIsValid() {
        val book = Json.decodeFromString<CommandBookDto>(CommandDefinitions.json)
        assertTrue(book.commands.isNotEmpty())
        for (command in book.commands) {
            assertTrue(command.say.isNotEmpty(), "${command.action} has no phrases")
            for (phrase in command.say) compiler.compile(phrase)
        }
        IntentParser()
    }

    @Test
    fun aCustomCommandBook() {
        val parser = IntentParser("""{"commands":[{"action":"next","say":["hop"]}]}""")
        assertEquals(IntentResult.Matched(VoiceCommand.NextTrack), parser.parse("Hop!"))
        assertEquals(IntentResult.NoMatch("pause"), parser.parse("pause"))
    }
}
