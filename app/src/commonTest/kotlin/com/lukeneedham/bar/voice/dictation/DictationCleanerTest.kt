package com.lukeneedham.bar.voice.dictation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class DictationCleanerTest {

    private class FakeStyler(private val answer: String?) : DictationStyler {
        val received = mutableListOf<String>()
        override suspend fun restyle(text: String): String? {
            received += text
            return answer
        }
    }

    @Test
    fun theModelGetsTheTextAfterTheStaticRulesAndTheNewLineWords() = runTest {
        val styler = FakeStyler(null)

        DictationCleaner(styler).clean("  Hi  new line Thanks. ")

        assertEquals(listOf("Hi\nThanks"), styler.received)
    }

    @Test
    fun theModelsTextIsTypedWhenItKeptTheWords() = runTest {
        val cleaner = DictationCleaner(FakeStyler("I got the tickets, they were cheap - come?"))

        assertEquals("I got the tickets, they were cheap - come?", cleaner.clean("I got the tickets. They were cheap. Come?"))
    }

    @Test
    fun aFullStopTheModelLeftAtTheEndIsRemovedAgain() = runTest {
        val cleaner = DictationCleaner(FakeStyler("Sounds good, see you at seven."))

        assertEquals("Sounds good, see you at seven", cleaner.clean("Sounds good. See you at seven."))
    }

    @Test
    fun aModelThatChangedTheWordsIsIgnored() = runTest {
        val cleaner = DictationCleaner(FakeStyler("Sorry, I cannot help with that"))

        assertEquals("what is the time", cleaner.clean("what is the time."))
    }

    @Test
    fun withNoModelTheStaticRulesAloneAreApplied() = runTest {
        assertEquals("Hi\n\nThanks", DictationCleaner(FakeStyler(null)).clean("Hi New Paragraph Thanks."))
    }

    @Test
    fun anEmptyTranscriptDoesNotCallTheModel() = runTest {
        val styler = FakeStyler("x")

        assertEquals("", DictationCleaner(styler).clean("  "))
        assertEquals(emptyList(), styler.received)
    }
}
