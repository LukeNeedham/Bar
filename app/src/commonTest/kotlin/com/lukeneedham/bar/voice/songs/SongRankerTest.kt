package com.lukeneedham.bar.voice.songs

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class SongRankerTest {

    private val ranker = SongRanker()

    private fun track(title: String, artist: String) = SongCandidate("spotify:track:$title$artist", title, artist)
    private fun artist(name: String) = SongCandidate("spotify:artist:$name", name, "", isArtist = true)

    private fun confident(spoken: String, candidates: List<SongCandidate>): SongCandidate {
        val match = ranker.match(spoken, candidates)
        assertIs<SongMatch.Confident>(match)
        return match.candidate
    }

    @Test
    fun aByInTheTitleAndOneBetweenTitleAndArtistAreBothUnderstood() {
        val right = track("Stand by Me", "Ben E. King")
        val others = listOf(track("Stand by Me", "Oasis"), track("Ben", "Michael Jackson"), right)
        assertEquals(right, confident("stand by me by ben e king", others))
    }

    @Test
    fun anArtistWithByInTheName() {
        val right = track("Good Vibrations", "Hot Chip by Moby")
        assertEquals(right, confident("good vibrations by hot chip by moby", listOf(track("Good Vibrations", "The Beach Boys"), right)))
    }

    @Test
    fun theTitleAndTheArtistFromTheSlot() {
        val right = track("Dog Days Are Over", "Florence + The Machine")
        val candidates = listOf(track("Dog Days Are Over - Live", "Florence + The Machine"), right, artist("Florence + The Machine"))
        assertEquals(right, confident("dog days are over by florence and the machine", candidates))
    }

    @Test
    fun accentsAreIgnored() {
        val right = track("Señorita", "Shawn Mendes")
        assertEquals(right, confident("senorita by shawn mendes", listOf(track("Señorita Bonita", "Other"), right)))
    }

    @Test
    fun aRemasterAndAFeaturingAreNotHeldAgainstATrack() {
        val right = track("Bohemian Rhapsody - Remastered 2011", "Queen")
        assertEquals(right, confident("bohemian rhapsody", listOf(right)))
        assertEquals(listOf("bohemian", "rhapsody"), TitleNormalizer().words("Bohemian Rhapsody (Remastered 2011)"))
        assertEquals(listOf("song", "name"), TitleNormalizer().words("Song Name (feat. Someone)"))
        assertEquals(listOf("song", "name"), TitleNormalizer().words("Song Name - Single Version"))
    }

    @Test
    fun aCloseMisspellingOfADutchTitleStillMatches() {
        val right = track("Ik ben verliefd op jou", "Marco Borsato")
        assertEquals(right, confident("ik ben verliefd op jouw by marco borsato", listOf(track("Kleine Jongen", "Marco Borsato"), right)))
    }

    @Test
    fun aCloseMisspellingOfASpanishTitleStillMatches() {
        val right = track("Despacito", "Luis Fonsi")
        assertEquals(right, confident("despasito by luis fonsi", listOf(track("Echame La Culpa", "Luis Fonsi"), right)))
    }

    @Test
    fun aCoverWithExtraWordsScoresBelowTheOriginal() {
        val original = track("Hallelujah", "Leonard Cohen")
        val cover = track("Hallelujah (Live Acoustic Tribute Version)", "Some Band")
        val ranked = ranker.rank("hallelujah by leonard cohen", listOf(cover, original))
        assertEquals(original, ranked.first().candidate)
    }

    @Test
    fun theSameSongListedTwiceIsNotAmbiguous() {
        val one = track("Imagine", "John Lennon")
        val again = SongCandidate("spotify:track:other", "Imagine - Remastered 2010", "John Lennon")
        assertEquals(one, confident("imagine by john lennon", listOf(one, again)))
    }

    @Test
    fun whenNothingExplainsTheWordsItDoesNotGuess() {
        val match = ranker.match("purple banana tango", listOf(track("Imagine", "John Lennon"), track("Hello", "Adele")))
        assertEquals(SongMatch.None, match)
    }

    @Test
    fun aPartialMatchIsAskedAbout() {
        val match = ranker.match("love", listOf(track("Love Me Do", "The Beatles"), track("Love Story", "Taylor Swift"), track("Crazy in Love", "Beyonce")))
        assertIs<SongMatch.Unsure>(match)
        assertEquals(2, match.options.size)
    }

    @Test
    fun twoCloseSongsAreAskedAbout() {
        val adele = track("Hello", "Adele")
        val lionel = track("Hello", "Lionel Richie")
        val match = ranker.match("hello", listOf(adele, lionel))
        assertEquals(SongMatch.Unsure(listOf(adele, lionel)), match)
    }

    @Test
    fun theArtistIsPlayedWhenItsNameIsWhatWasSaid() {
        val florence = artist("Florence + The Machine")
        val candidates = listOf(track("Dog Days Are Over", "Florence + The Machine"), florence)
        assertEquals(florence, confident("florence and the machine", candidates))
    }

    @Test
    fun noCandidatesIsNoMatch() {
        assertEquals(SongMatch.None, ranker.match("anything", emptyList()))
        assertTrue(ranker.rank("", listOf(artist("A"))).isEmpty())
    }

    @Test
    fun anArtistWrittenAsOneWordIsTheArtistListedAsSeveral() {
        val right = artist("Bring Me the Horizon")
        val others = listOf(artist("Bring Me the Horizon Tribute"), track("The Horizon", "Someone"), right)
        assertEquals(right, confident("BringMeTheHorizon", others))
    }

    @Test
    fun aSongOfAnArtistWrittenAsOneWordIsFound() {
        val right = track("Can You Feel My Heart", "Bring Me the Horizon")
        val others = listOf(track("Can You Feel My Heart", "Cover Band"), right)
        assertEquals(right, confident("can you feel my heart by bringmethehorizon", others))
    }

    @Test
    fun wordsSaidApartAreTheOneWordOfAName() {
        val right = artist("Blackpink")
        assertEquals(right, confident("black pink", listOf(artist("Black Sabbath"), right)))
    }
}
