package com.lukeneedham.bar.voice.dictation

import kotlin.test.Test
import kotlin.test.assertEquals

class InformalDictationRulesTest {

    @Test
    fun theFullStopAtTheEndOfTheMessageGoes() {
        assertEquals("See you soon", InformalDictationRules.apply("See you soon."))
        assertEquals("See you soon", InformalDictationRules.apply("  See you soon. \n"))
    }

    @Test
    fun anEllipsisAndOtherEndingsStay() {
        assertEquals("wait...", InformalDictationRules.apply("wait..."))
        assertEquals("really?", InformalDictationRules.apply("really?"))
        assertEquals("Hi. Bye", InformalDictationRules.apply("Hi. Bye."))
    }

    @Test
    fun onlyTheEndOfTheWholeMessageLosesItsFullStop() {
        assertEquals("One.\nTwo", InformalDictationRules.apply("One.\nTwo."))
    }

    @Test
    fun spacingIsTidiedAndLineBreaksKept() {
        assertEquals("a b\nc", InformalDictationRules.apply("a  b \n  c"))
    }

    @Test
    fun runningItTwiceChangesNothing() {
        val once = InformalDictationRules.apply("Hello  there.\n\nBye.")
        assertEquals(once, InformalDictationRules.apply(once))
    }

    @Test
    fun theUsersPhrasesBecomeLowerCaseAbbreviations() {
        assertEquals("btw tbh it is fine atm", InformalDictationRules.apply("By the way, To be honest it is fine at the moment"))
        assertEquals("lmk what it is like irl", InformalDictationRules.apply("Let me know what it is like in real life."))
    }

    @Test
    fun aPhraseInsideAnotherWordIsLeftAlone() {
        assertEquals("tolet me knowledge", InformalDictationRules.apply("tolet me knowledge"))
    }

    @Test
    fun thePhrasesAreTypedShortAndInLowercase() {
        assertEquals("btw, I am late", InformalDictationRules.apply("By the way, I am late"))
        assertEquals("tbh it was fine", InformalDictationRules.apply("To be honest it was fine"))
        assertEquals("lmk when you are in", InformalDictationRules.apply("Let me know when you are in"))
        assertEquals("busy atm", InformalDictationRules.apply("busy at the moment"))
        assertEquals("not irl", InformalDictationRules.apply("not in real life"))
        assertEquals("btw", InformalDictationRules.apply("by-the-way"))
    }

    @Test
    fun okIsAlwaysLowercaseButNotInsideAnotherWord() {
        assertEquals("ok, ok and ok", InformalDictationRules.apply("OK, Ok and ok"))
        assertEquals("ok Brooklyn token", InformalDictationRules.apply("Okay Brooklyn token"))
    }

    @Test
    fun okayBecomesOk() {
        assertEquals("ok sounds good", InformalDictationRules.apply("Okay sounds good"))
        assertEquals("ok, ok", InformalDictationRules.apply("okay, OKAY"))
    }

    @Test
    fun onMyWayBecomesOmw() {
        assertEquals("omw", InformalDictationRules.apply("On my way."))
        assertEquals("I am omw now", InformalDictationRules.apply("I am on my way now"))
    }

    @Test
    fun noCommaBeforeAConjunction() {
        assertEquals(
            "I'm a little bit busy atm but I'm omw",
            InformalDictationRules.apply("I'm a little bit busy at the moment, but I'm on my way."),
        )
        assertEquals("busy so I left because it rained", InformalDictationRules.apply("busy, so I left, because it rained"))
        assertEquals("tea, coffee, and milk", InformalDictationRules.apply("tea, coffee, and milk"))
        assertEquals("Hi but", InformalDictationRules.apply("Hi, but"))
    }

    @Test
    fun noCommaBeforeAShortForm() {
        assertEquals("I'm omw atm btw", InformalDictationRules.apply("I'm on my way at the moment, by the way"))
        assertEquals("busy atm btw", InformalDictationRules.apply("busy atm, btw."))
        assertEquals("sorry omw", InformalDictationRules.apply("sorry, on my way"))
    }

    @Test
    fun theCommaAfterAShortFormAndBeforeOkStays() {
        assertEquals("btw, I am late", InformalDictationRules.apply("by the way, I am late"))
        assertEquals("yes, ok", InformalDictationRules.apply("yes, okay"))
    }

    @Test
    fun aCommaBeforeAnOrdinaryWordStays() {
        assertEquals("yes, please, thanks", InformalDictationRules.apply("yes, please, thanks"))
        assertEquals("a, band", InformalDictationRules.apply("a, band"))
    }

    @Test
    fun momIsTypedMum() {
        assertEquals("Mum tells me", InformalDictationRules.apply("Mom tells me"))
        assertEquals("ask mum and my mums", InformalDictationRules.apply("ask mom and my moms"))
        assertEquals("mummy", InformalDictationRules.apply("mommy"))
        assertEquals("moment", InformalDictationRules.apply("moment"))
    }

    @Test
    fun itLooksAtTheStartOfASentenceLosesTheIt() {
        assertEquals("Looks like an interesting book", InformalDictationRules.apply("It looks like an interesting book"))
        assertEquals("Thanks. Sounds fun", InformalDictationRules.apply("Thanks. It sounds fun"))
        assertEquals("I think it looks fine", InformalDictationRules.apply("I think it looks fine"))
    }

    @Test
    fun aGreetingGetsACommaAfterTheName() {
        assertEquals("Hi Margaret, Merry Christmas", InformalDictationRules.apply("Hi Margaret Merry Christmas"))
        assertEquals("Hi Margaret, how are you", InformalDictationRules.apply("Hi Margaret, how are you"))
        assertEquals("Hi there", InformalDictationRules.apply("Hi there"))
    }
}
