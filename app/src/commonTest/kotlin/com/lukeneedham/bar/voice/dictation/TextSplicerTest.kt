package com.lukeneedham.bar.voice.dictation

import kotlin.test.Test
import kotlin.test.assertEquals

class TextSplicerTest {

    @Test
    fun insertsAtTheCursor() {
        assertEquals(SplicedText("Hello big world", 10), TextSplicer.splice("Hello world", 6, 6, "big "))
    }

    @Test
    fun replacesTheSelection() {
        assertEquals(SplicedText("Hello there", 11), TextSplicer.splice("Hello world", 6, 11, "there"))
    }

    @Test
    fun aSelectionMadeBackwardsIsTheSame() {
        assertEquals(SplicedText("Hello there", 11), TextSplicer.splice("Hello world", 11, 6, "there"))
    }

    @Test
    fun insertsAtTheStartAndAtTheEnd() {
        assertEquals(SplicedText("Oh Hello", 3), TextSplicer.splice("Hello", 0, 0, "Oh "))
        assertEquals(SplicedText("Hello!", 6), TextSplicer.splice("Hello", 5, 5, "!"))
    }

    @Test
    fun noCursorMeansTheEnd() {
        assertEquals(SplicedText("Hello!", 6), TextSplicer.splice("Hello", -1, -1, "!"))
    }

    @Test
    fun anEmptyFieldTakesTheWholeText() {
        assertEquals(SplicedText("Hi", 2), TextSplicer.splice("", 0, 0, "Hi"))
    }

    @Test
    fun aCursorPastTheEndIsKeptInside() {
        assertEquals(SplicedText("Hello!", 6), TextSplicer.splice("Hello", 9, 9, "!"))
    }
}
