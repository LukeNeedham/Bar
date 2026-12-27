package com.lukeneedham.bar.voice.songs

import kotlin.test.Test
import kotlin.test.assertEquals

class SpaceTolerantWordsTest {

    private val words = SpaceTolerantWords { a, b -> if (a == b) 1.0 else 0.0 }

    @Test
    fun aWordMadeOfSeveralWordsOfTheCandidateIsSplit() {
        assertEquals(listOf("bring", "me", "the", "horizon"), words.align(listOf("bringmethehorizon"), listOf("bring", "me", "the", "horizon")))
    }

    @Test
    fun theRestOfTheSentenceIsKept() {
        assertEquals(
            listOf("play", "bring", "me", "the", "horizon"),
            words.align(listOf("play", "bringmethehorizon"), listOf("bring", "me", "the", "horizon")),
        )
    }

    @Test
    fun wordsSaidApartThatAreOneWordOfTheCandidateAreJoined() {
        assertEquals(listOf("blackpink"), words.align(listOf("black", "pink"), listOf("blackpink")))
    }

    @Test
    fun wordsThatAreAlreadyRightOrUnrelatedAreLeftAlone() {
        assertEquals(listOf("stand", "by", "me"), words.align(listOf("stand", "by", "me"), listOf("stand", "by", "me")))
        assertEquals(listOf("something", "else"), words.align(listOf("something", "else"), listOf("bring", "me")))
    }

    @Test
    fun aShortWordIsNeverJoinedOrSplit() {
        assertEquals(listOf("a", "b"), words.align(listOf("a", "b"), listOf("ab")))
    }
}
