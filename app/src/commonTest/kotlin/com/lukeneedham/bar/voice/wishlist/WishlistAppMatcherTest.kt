package com.lukeneedham.bar.voice.wishlist

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class WishlistAppMatcherTest {

    private val lyricTutor = WishlistApp("LyricTutor", "LukeNeedham/LyricTutor")
    private val flagTutor = WishlistApp("FlagTutor", "LukeNeedham/FlagTutor")
    private val companion = WishlistApp("LT Companion", "LukeNeedham/LT-Companion")
    private val bar = WishlistApp("Bar", "LukeNeedham/Bar")
    private val apps = listOf(lyricTutor, flagTutor, companion, bar)
    private val matcher = WishlistAppMatcher()

    @Test
    fun spacesAndCaseDoNotCount() {
        assertEquals(WishlistMatch.Found(lyricTutor, ""), matcher.match("Lyric Tutor", apps))
        assertEquals(WishlistMatch.Found(lyricTutor, ""), matcher.match("lyrictutor", apps))
        assertEquals(WishlistMatch.Found(companion, ""), matcher.match("LT companion", apps))
    }

    @Test
    fun aCloseMisspellingIsFine() {
        assertEquals(WishlistMatch.Found(lyricTutor, ""), matcher.match("lyrik tutor", apps))
    }

    @Test
    fun whatFollowsTheNameIsHandedBackAsTheStartOfTheItem() {
        val match = matcher.match("Lyric Tutor, I want it to show the back button in pink", apps)
        assertEquals(WishlistMatch.Found(lyricTutor, "i want it to show the back button in pink"), match)
        assertEquals(WishlistMatch.Found(bar, "show the volume"), matcher.match("bar show the volume", apps))
    }

    @Test
    fun aWordThatTwoAppsShareIsNotGuessed() {
        val match = assertIs<WishlistMatch.Unclear>(matcher.match("tutor", apps))
        assertEquals(setOf(lyricTutor, flagTutor), match.apps.toSet())
    }

    @Test
    fun aNameThatFitsNothingIsNone() {
        assertEquals(WishlistMatch.None, matcher.match("banana split", apps))
        assertEquals(WishlistMatch.None, matcher.match("", apps))
        assertEquals(WishlistMatch.None, matcher.match("lyric tutor", emptyList()))
    }
}
