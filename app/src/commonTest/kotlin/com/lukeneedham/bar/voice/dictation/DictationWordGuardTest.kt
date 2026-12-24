package com.lukeneedham.bar.voice.dictation

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DictationWordGuardTest {

    @Test
    fun punctuationAndCapitalsMayChange() {
        assertTrue(DictationWordGuard.keepsWords("I got the tickets. They were cheap.", "I got the tickets, they were cheap"))
    }

    @Test
    fun aChangedWordIsRefused() {
        assertFalse(DictationWordGuard.keepsWords("I got the tickets", "I bought the tickets"))
    }

    @Test
    fun anAnswerInPlaceOfTheTextIsRefused() {
        assertFalse(DictationWordGuard.keepsWords("what is the time", "I am sorry, I cannot help with that"))
    }

    @Test
    fun aLostLineBreakIsRefused() {
        assertFalse(DictationWordGuard.keepsWords("Hi\n\nThanks", "Hi, thanks"))
    }
}
