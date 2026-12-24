package com.lukeneedham.bar.voice.dictation

import com.lukeneedham.bar.voice.BikeModeTestRig
import com.lukeneedham.bar.voice.bike.BikeSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class DictationCleanerTest {

    private class FakeStyler(private val answer: String?) : DictationStyler {
        val received = mutableListOf<String>()
        val prompts = mutableListOf<String>()
        override suspend fun restyle(text: String, prompt: String): String? {
            received += text
            prompts += prompt
            return answer
        }
    }

    private fun cleaner(styler: DictationStyler, settings: BikeSettings = BikeSettings()) =
        DictationCleaner(styler, BikeModeTestRig.FakeSettings(settings))

    @Test
    fun theModelGetsTheTextAfterTheStaticRulesAndTheNewLineWords() = runTest {
        val styler = FakeStyler(null)

        cleaner(styler).clean("  Hi  new line Thanks. ")

        assertEquals(listOf("Hi\nThanks"), styler.received)
    }

    @Test
    fun theModelsTextIsTypedWhenItKeptTheWords() = runTest {
        val cleaner = cleaner(FakeStyler("I got the tickets, they were cheap - come?"))

        assertEquals("I got the tickets, they were cheap - come?", cleaner.clean("I got the tickets. They were cheap. Come?"))
    }

    @Test
    fun aFullStopTheModelLeftAtTheEndIsRemovedAgain() = runTest {
        val cleaner = cleaner(FakeStyler("Sounds good, see you at seven."))

        assertEquals("Sounds good, see you at seven", cleaner.clean("Sounds good. See you at seven."))
    }

    @Test
    fun aModelThatChangedTheWordsIsIgnored() = runTest {
        val cleaner = cleaner(FakeStyler("Sorry, I cannot help with that"))

        assertEquals("what is the time", cleaner.clean("what is the time."))
    }

    @Test
    fun withNoModelTheStaticRulesAloneAreApplied() = runTest {
        assertEquals("Hi\n\nThanks", cleaner(FakeStyler(null)).clean("Hi New Paragraph Thanks."))
    }

    @Test
    fun anEmptyTranscriptDoesNotCallTheModel() = runTest {
        val styler = FakeStyler("x")

        assertEquals("", cleaner(styler).clean("  "))
        assertEquals(emptyList(), styler.received)
    }

    @Test
    fun unchangedTypesWhatWasHeardAndNeverCallsTheModel() = runTest {
        val styler = FakeStyler("never used")

        val typed = cleaner(styler, BikeSettings(dictationMode = DictationMode.Unchanged)).clean("Okay, by the way. Hi new line there.")

        assertEquals("Okay, by the way. Hi\nthere.", typed)
        assertEquals(emptyList(), styler.received)
    }

    @Test
    fun theModeDecidesTheInstructionsTheModelGets() = runTest {
        val styler = FakeStyler(null)

        cleaner(styler).clean("hello")
        cleaner(styler, BikeSettings(dictationStylePrompts = mapOf(DictationMode.Informal to "my own"))).clean("hello")
        cleaner(styler, BikeSettings(dictationStylePrompts = mapOf(DictationMode.Informal to "  "))).clean("hello")

        assertEquals(listOf(DictationMode.Informal.defaultPrompt, "my own", DictationMode.Informal.defaultPrompt), styler.prompts)
    }
}
