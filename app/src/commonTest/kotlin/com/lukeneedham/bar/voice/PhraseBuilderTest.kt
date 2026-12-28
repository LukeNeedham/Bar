package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.BuilderToken
import com.lukeneedham.bar.voice.bike.CommandAction
import com.lukeneedham.bar.voice.bike.CommandDefinitions
import com.lukeneedham.bar.voice.bike.IntentParser
import com.lukeneedham.bar.voice.bike.PhraseBuilder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PhraseBuilderTest {

    private val book = """
        {
          "commands": [
            { "action": "pause", "say": ["pause [the] (music|song)"] },
            { "action": "playArtist", "say": ["play [the] artist {query}", "play (anything|any music) by {query}"] },
            { "action": "playSong", "say": ["play {query}"] },
            { "action": "currentTime", "say": ["what time is it [now|right now]"] }
          ]
        }
    """

    private val builder = PhraseBuilder(book)

    private fun words(vararg text: String) = text.map { BuilderToken.Word(it) }

    @Test
    fun theFirstWordsAreThoseThatThePhrasesOfTheBookBeginWith() {
        assertEquals(listOf("pause", "play", "what"), builder.step(emptyList()).words)
    }

    @Test
    fun afterAWordOnlyThePhrasesThatBeginWithItRemain() {
        val step = builder.step(words("play"))
        assertEquals(listOf("the", "artist", "anything", "any music"), step.words)
        assertEquals(listOf("query"), step.slots)
        assertEquals(listOf(CommandAction.playArtist, CommandAction.playSong), step.actions)
        assertFalse(step.canFinish)
    }

    @Test
    fun anOptionalWordCanBeLeftOut() {
        // "the" is optional: "artist" is offered at once, and after "the" it is the only way on
        assertEquals(listOf("artist"), builder.step(words("play", "the")).words)
        assertEquals(listOf("query"), builder.step(words("play", "artist")).slots)
    }

    @Test
    fun aFreePartIsFilledWithText() {
        val step = builder.step(words("play", "artist") + BuilderToken.Slot("query", "daft punk"))
        assertTrue(step.canFinish)
        assertEquals(emptyList(), step.words)
        assertEquals(emptyList(), step.slots)
    }

    @Test
    fun aPhraseIsWholeWhenOnlyOptionalPartsAreLeft() {
        assertFalse(builder.step(words("what")).canFinish)
        val step = builder.step(words("what", "time", "is", "it"))
        assertTrue(step.canFinish)
        assertEquals(listOf("now", "right now"), step.words)
    }

    @Test
    fun aWordThatNoPhraseOffersLeavesNothing() {
        val step = builder.step(words("dance"))
        assertEquals(emptyList(), step.words)
        assertFalse(step.canFinish)
    }

    @Test
    fun everyPhraseOfTheRealBookCanBeBuiltAndIsUnderstood() {
        // The builder is derived from the book: following its offers always ends in a text that fits a phrase of the book
        val real = PhraseBuilder(CommandDefinitions.json)
        val parser = IntentParser()
        val first = real.step(emptyList())
        assertTrue(first.words.isNotEmpty())
        for (start in first.words) {
            var tokens: List<BuilderToken> = words(start)
            var guard = 0
            while (!real.step(tokens).canFinish && guard++ < 20) {
                val step = real.step(tokens)
                tokens = tokens + when {
                    step.words.isNotEmpty() -> BuilderToken.Word(step.words.first())
                    step.slots.isNotEmpty() -> BuilderToken.Slot(step.slots.first(), "daft punk")
                    else -> break
                }
            }
            if (real.step(tokens).canFinish) {
                val text = tokens.joinToString(" ") { it.text }
                assertTrue(parser.explain(text).attempts.isNotEmpty(), text)
            }
        }
    }
}
