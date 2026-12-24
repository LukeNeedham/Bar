package com.lukeneedham.bar.voice.dictation

import kotlin.test.Test
import kotlin.test.assertEquals

class DictationStaticRulesTest {

    @Test
    fun theFullStopAtTheEndOfTheMessageGoes() {
        assertEquals("See you soon", DictationStaticRules.apply("See you soon."))
        assertEquals("See you soon", DictationStaticRules.apply("  See you soon. \n"))
    }

    @Test
    fun anEllipsisAndOtherEndingsStay() {
        assertEquals("wait...", DictationStaticRules.apply("wait..."))
        assertEquals("really?", DictationStaticRules.apply("really?"))
        assertEquals("Hi. Bye", DictationStaticRules.apply("Hi. Bye."))
    }

    @Test
    fun onlyTheEndOfTheWholeMessageLosesItsFullStop() {
        assertEquals("One.\nTwo", DictationStaticRules.apply("One.\nTwo."))
    }

    @Test
    fun spacingIsTidiedAndLineBreaksKept() {
        assertEquals("a b\nc", DictationStaticRules.apply("a  b \n  c"))
    }

    @Test
    fun runningItTwiceChangesNothing() {
        val once = DictationStaticRules.apply("Hello  there.\n\nBye.")
        assertEquals(once, DictationStaticRules.apply(once))
    }

    @Test
    fun theUsersPhrasesBecomeLowerCaseAbbreviations() {
        assertEquals("btw tbh it is fine atm", DictationStaticRules.apply("By the way, To be honest it is fine at the moment"))
        assertEquals("lmk what it is like irl", DictationStaticRules.apply("Let me know what it is like in real life."))
    }

    @Test
    fun aPhraseInsideAnotherWordIsLeftAlone() {
        assertEquals("tolet me knowledge", DictationStaticRules.apply("tolet me knowledge"))
    }

    @Test
    fun thePhrasesAreTypedShortAndInLowercase() {
        assertEquals("btw, I am late", DictationStaticRules.apply("By the way, I am late"))
        assertEquals("tbh it was fine", DictationStaticRules.apply("To be honest it was fine"))
        assertEquals("lmk when you are in", DictationStaticRules.apply("Let me know when you are in"))
        assertEquals("busy atm", DictationStaticRules.apply("busy at the moment"))
        assertEquals("not irl", DictationStaticRules.apply("not in real life"))
        assertEquals("btw", DictationStaticRules.apply("by-the-way"))
    }

    @Test
    fun okIsAlwaysLowercaseButNotInsideAnotherWord() {
        assertEquals("ok, ok and ok", DictationStaticRules.apply("OK, Ok and ok"))
        assertEquals("ok Brooklyn token", DictationStaticRules.apply("Okay Brooklyn token"))
    }

    @Test
    fun okayBecomesOk() {
        assertEquals("ok sounds good", DictationStaticRules.apply("Okay sounds good"))
        assertEquals("ok, ok", DictationStaticRules.apply("okay, OKAY"))
    }

    @Test
    fun onMyWayBecomesOmw() {
        assertEquals("omw", DictationStaticRules.apply("On my way."))
        assertEquals("I am omw now", DictationStaticRules.apply("I am on my way now"))
    }

    @Test
    fun noCommaBeforeAConjunction() {
        assertEquals(
            "I'm a little bit busy atm but I'm omw",
            DictationStaticRules.apply("I'm a little bit busy at the moment, but I'm on my way."),
        )
        assertEquals("busy so I left because it rained", DictationStaticRules.apply("busy, so I left, because it rained"))
        assertEquals("tea, coffee, and milk", DictationStaticRules.apply("tea, coffee, and milk"))
        assertEquals("Hi but", DictationStaticRules.apply("Hi, but"))
    }

    @Test
    fun noCommaBeforeAShortForm() {
        assertEquals("I'm omw atm btw", DictationStaticRules.apply("I'm on my way at the moment, by the way"))
        assertEquals("busy atm btw", DictationStaticRules.apply("busy atm, btw."))
        assertEquals("sorry omw", DictationStaticRules.apply("sorry, on my way"))
    }

    @Test
    fun theCommaAfterAShortFormAndBeforeOkStays() {
        assertEquals("btw, I am late", DictationStaticRules.apply("by the way, I am late"))
        assertEquals("yes, ok", DictationStaticRules.apply("yes, okay"))
    }

    @Test
    fun aCommaBeforeAnOrdinaryWordStays() {
        assertEquals("yes, please, thanks", DictationStaticRules.apply("yes, please, thanks"))
        assertEquals("a, band", DictationStaticRules.apply("a, band"))
    }
}
