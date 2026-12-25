package com.lukeneedham.bar.voice.wishlist

import kotlin.test.Test
import kotlin.test.assertEquals

class WishlistAnswerParserTest {

    private val parser = WishlistAnswerParser()

    @Test
    fun yes() {
        for (text in listOf("yes", "Yes please.", "yeah go ahead", "sure", "okay", "start it", "do it")) {
            assertEquals(WishlistAnswer.Yes, parser.parse(text), text)
        }
    }

    @Test
    fun no() {
        for (text in listOf("no", "No, thanks.", "not now", "later", "never mind", "don't")) {
            assertEquals(WishlistAnswer.No, parser.parse(text), text)
        }
    }

    @Test
    fun aNoBeatsAYes() {
        assertEquals(WishlistAnswer.No, parser.parse("no, not yet, maybe okay later"))
    }

    @Test
    fun aWordThatContainsAYesWordIsNotAYes() {
        assertEquals(WishlistAnswer.Unknown, parser.parse("yesterday it snowed"))
        assertEquals(WishlistAnswer.Unknown, parser.parse("banana"))
        assertEquals(WishlistAnswer.Unknown, parser.parse(""))
    }
}
