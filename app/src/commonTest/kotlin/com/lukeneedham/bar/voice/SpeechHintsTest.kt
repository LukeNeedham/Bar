package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.BikeSettings
import com.lukeneedham.bar.voice.bike.IntentParser
import com.lukeneedham.bar.voice.bike.IntentResult
import com.lukeneedham.bar.voice.bike.SpeechHints
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class SpeechHintsTest {

    private val book = """
        {
          "greetings": ["Hey", "Hi"],
          "commands": [
            { "action": "askLlm", "hints": ["Gemi", "Clanker"], "say": ["[hey|hi] (gemi|jemmy|clanker) {question}"] },
            { "action": "setTimer", "hints": ["timer"], "say": ["timer {duration}"] },
            { "action": "pause", "say": ["pause"] }
          ]
        }
    """

    private fun hints(
        settings: BikeSettings = BikeSettings(),
        nicknames: Map<String, String> = emptyMap(),
        scope: kotlinx.coroutines.CoroutineScope,
        json: String = book,
    ) = SpeechHints(BikeModeTestRig.FakeSettings(settings), BikeModeTestRig.FakeNicknames(nicknames), scope, json)

    @Test
    fun theTriggerWordsAndTheCommandWordsComeFromTheBookAndNotTheOddSpellings() = runTest {
        val result = hints(scope = backgroundScope).refresh()
        assertEquals(listOf("Gemi", "Clanker", "Hey", "Hi", "timer"), result)
    }

    @Test
    fun theNamesComeFromTheAliasesAndTheNicknamesAfterTheTriggerWords() = runTest {
        val settings = BikeSettings(aliasesText = "# people\njudith, judy = Judith Smith | 1 Example Road\nwork = Office")
        val result = hints(settings, mapOf("com.spotify.music" to "music, tunes"), backgroundScope).refresh()
        assertEquals(listOf("Gemi", "Clanker", "judith", "judy", "work", "music", "tunes", "Hey", "Hi", "timer"), result)
    }

    @Test
    fun aWordIsNeverTwiceWhateverItsCase() = runTest {
        val result = hints(BikeSettings(aliasesText = "gemi, Timer = Someone"), scope = backgroundScope).refresh()
        assertEquals(listOf("Gemi", "Clanker", "timer", "Hey", "Hi"), result)
    }

    @Test
    fun theListIsCappedAndTheTriggerWordsStay() = runTest {
        val names = (1..100).joinToString(", ") { "name$it" }
        val result = hints(BikeSettings(aliasesText = "$names = Someone"), scope = backgroundScope).refresh()
        assertEquals(SpeechHints.maxWords, result.size)
        assertEquals(listOf("Gemi", "Clanker", "name1"), result.take(3))
        assertTrue(result.joinToString(", ").length <= SpeechHints.maxCharacters)
    }

    @Test
    fun theListIsAlsoCappedByItsLength() = runTest {
        val long = "a".repeat(100)
        val result = hints(BikeSettings(aliasesText = (1..10).joinToString(", ") { "$long$it" } + " = Someone"), scope = backgroundScope).refresh()
        assertTrue(result.joinToString(", ").length <= SpeechHints.maxCharacters)
        assertEquals(listOf("Gemi", "Clanker"), result.take(2))
    }

    @Test
    fun beforeTheNamesAreLoadedLatestHoldsTheBookWordsAndAfterwardsTheNames() = runTest {
        val subject = hints(BikeSettings(aliasesText = "judith = Judith Smith"), scope = backgroundScope)
        // Whether the background load has run yet depends on the dispatcher: either way the trigger words come first
        assertEquals(listOf("Gemi", "Clanker"), subject.latest.take(2))
        advanceUntilIdle()
        assertEquals(listOf("Gemi", "Clanker", "judith", "Hey", "Hi", "timer"), subject.latest)
    }

    @Test
    fun everyTriggerWordOfTheRealBookIsAWordThatTheBookMatches() = runTest {
        val parser = IntentParser()
        val triggers = hints(scope = backgroundScope, json = com.lukeneedham.bar.voice.bike.CommandDefinitions.json).refresh().take(6)
        assertEquals("Gemi", triggers.first())
        assertTrue("Clanker" in triggers)
        triggers.forEach { word ->
            assertIs<IntentResult.Matched>(parser.parse("$word what is the capital of France"), "$word is a hint but not a trigger word")
        }
    }
}
