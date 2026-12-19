package com.lukeneedham.bar.voice.dictation

import kotlin.test.Test
import kotlin.test.assertEquals

class DictationFormatterTest {

    @Test
    fun newLineAndNewParagraphBecomeBreaks() {
        assertEquals("See you soon\nBest, Luke", DictationFormatter.format("See you soon new line Best, Luke"))
        assertEquals("Hi\n\nThanks", DictationFormatter.format("Hi New Paragraph Thanks"))
    }

    @Test
    fun otherWordsAreLeftAlone() {
        assertEquals("open Spotify and set a timer", DictationFormatter.format("  open Spotify and set a timer "))
    }
}
