package com.lukeneedham.bar.voice.tts

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SentenceSplitterTest {
    @Test
    fun shortTextIsOnePiece() {
        assertEquals(listOf("Timer set."), SentenceSplitter.split("  Timer set. "))
        assertEquals(emptyList<String>(), SentenceSplitter.split("   "))
    }

    @Test
    fun sentencesAreGroupedUntilAPieceIsLongEnough() {
        val text = "The moon is far. It is about 384,000 kilometres away from us. Light takes about 1.3 seconds to get there. That is quick."
        assertEquals(
            listOf(
                "The moon is far. It is about 384,000 kilometres away from us.",
                "Light takes about 1.3 seconds to get there. That is quick.",
            ),
            SentenceSplitter.split(text),
        )
    }

    @Test
    fun aShortTailJoinsThePieceBefore() {
        val first = "This first sentence is long enough on its own to close."
        assertEquals(listOf("$first Ok."), SentenceSplitter.split("$first Ok."))
    }

    @Test
    fun aDecimalPointIsNotAnEnd() {
        assertEquals(listOf("Pi is 3.14159 roughly."), SentenceSplitter.split("Pi is 3.14159 roughly."))
    }

    @Test
    fun aVeryLongSentenceIsCutAtSpaces() {
        val text = List(600) { "word" }.joinToString(" ")
        val pieces = SentenceSplitter.split(text)
        assertTrue(pieces.size > 1)
        assertTrue(pieces.all { it.length <= SentenceSplitter.maxChars })
        assertEquals(text, pieces.joinToString(" "))
    }
}
