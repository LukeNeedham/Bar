package com.lukeneedham.bar.voice.songs

import com.lukeneedham.bar.voice.taste.MusicTaste
import com.lukeneedham.bar.voice.taste.TasteReason
import com.lukeneedham.bar.voice.taste.TasteStatus
import com.lukeneedham.bar.voice.taste.TasteTrack
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SongTasteBonusTest {

    private val ranker = SongRanker()

    private fun track(title: String, artist: String, id: String = title + artist) = SongCandidate("spotify:track:$id", title, artist)

    private fun taste(
        artists: List<String> = emptyList(),
        recent: List<TasteTrack> = emptyList(),
        top: List<TasteTrack> = emptyList(),
        library: Set<String> = emptySet(),
    ) = MusicTaste(topArtists = artists, topTracks = top, recentTracks = recent, status = TasteStatus.Ready, libraryUris = library)

    @Test
    fun withNoMusicTheRankingIsTheTextAlone() {
        val ranked = ranker.rank("odio by romeo santos", listOf(track("Odio", "Romeo Santos"), track("Odio", "Someone")))
        assertTrue(ranked.all { it.bonus == 0.0 && it.reason == null })
    }

    @Test
    fun aFavouriteBreaksATieBetweenTwoEqualMatches() {
        val mine = track("Odio", "Romeo Santos, Drake", id = "mine")
        val other = track("Odio", "Someone Else", id = "other")
        // The same title, the artist not said: the text explains them alike
        val ranked = ranker.rank("odio", listOf(other, mine), taste(artists = listOf("Romeo Santos")))
        assertEquals(mine, ranked.first().candidate)
        assertEquals(TasteReason.TopArtist, ranked.first().reason)
    }

    @Test
    fun aSongInTheLibraryOrPlayedLatelyCountsMoreThanATopArtist() {
        val library = track("Odio", "Romeo Santos", id = "lib")
        val ranked = ranker.rank("odio", listOf(library), taste(artists = listOf("Romeo Santos"), library = setOf("spotify:track:lib")))
        assertEquals(TasteReason.InLibrary, ranked.first().reason)
        assertEquals(SongTasteBonus.libraryBonus, ranked.first().bonus)
        val recent = ranker.rank("odio", listOf(library), taste(recent = listOf(TasteTrack("spotify:track:x", "Odio", "Romeo Santos"))))
        assertEquals(TasteReason.PlayedRecently, recent.first().reason)
    }

    @Test
    fun aFavouriteNeverBeatsATextMatchAheadByMoreThanTheLargestBonus() {
        val exact = track("Stand by Me", "Ben E. King")
        val favourite = track("Stand Up", "Ben Howard", id = "fav")
        val ranked = ranker.rank(
            "stand by me by ben e king",
            listOf(favourite, exact),
            taste(artists = listOf("Ben Howard"), library = setOf("spotify:track:fav")),
        )
        assertEquals(exact, ranked.first().candidate)
    }

    @Test
    fun aMisheardTitleStillFindsTheSongOfATopArtist() {
        val mine = track("Despechá", "Rosalía", id = "mine")
        val unrelated = track("Despecho", "Someone Else", id = "other")
        val ranked = ranker.rank("despecho by rosalia", listOf(unrelated, mine), taste(artists = listOf("Rosalía")))
        assertEquals(mine, ranked.first().candidate)
    }

    @Test
    fun theBonusNeverMakesAWeakMatchConfidentOrHelpsWhatTheTextDoesNotExplain() {
        val unrelated = track("Completely Different", "Rosalía")
        val ranked = ranker.rank("odio", listOf(unrelated), taste(artists = listOf("Rosalía")))
        assertNull(ranked.first().reason)
        assertEquals(SongMatch.None, ranker.match("odio", listOf(unrelated), taste(artists = listOf("Rosalía"))))
    }

    @Test
    fun aFavouriteWithAMiddlingTextScoreIsAskedAboutNotPlayed() {
        val mine = track("Odio", "Romeo Santos, Drake", id = "mine")
        val library = setOf("spotify:track:mine")
        // The text explains only 70% of it: the bonus puts it first but never makes it confident
        val match = ranker.match("odio", listOf(mine), taste(library = library))
        assertIs<SongMatch.Unsure>(match)
        assertEquals(mine, match.options.first())
    }

    @Test
    fun anArtistResultIsHelpedByBeingATopArtist() {
        val ranked = ranker.rank("rosalia", listOf(SongCandidate("spotify:artist:1", "Rosalía", "", isArtist = true)), taste(artists = listOf("Rosalía")))
        assertEquals(TasteReason.TopArtist, ranked.first().reason)
    }

    @Test
    fun withoutTheListsAMusicThatNeedsALoginGivesNoBonus() {
        val ranked = ranker.rank("odio", listOf(track("Odio", "Romeo Santos")), MusicTaste(topArtists = listOf("Romeo Santos"), status = TasteStatus.NeedsLogin))
        assertEquals(0.0, ranked.first().bonus)
    }
}
