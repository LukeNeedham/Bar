package com.lukeneedham.bar.voice.taste

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TasteHintChooserTest {

    private val chooser = TasteHintChooser()

    private fun track(title: String) = TasteTrack("spotify:track:$title", title, "Someone")

    private val ready = MusicTaste(
        topArtists = listOf("Romeo Santos", "Rosalía", "Marco Borsato"),
        topTracks = listOf(track("Dos Días"), track("Odio")),
        recentTracks = listOf(track("Despechá"), track("Odio")),
        status = TasteStatus.Ready,
    )

    @Test
    fun theSourcesAreTakenInTurnEachInItsOwnOrder() {
        val result = chooser.choose(ready)
        assertEquals(listOf("Romeo Santos", "Despechá", "Dos Días", "Rosalía", "Odio", "Marco Borsato"), result)
    }

    @Test
    fun accentsAreKept() {
        assertTrue("Rosalía" in chooser.choose(ready))
        assertTrue("Despechá" in chooser.choose(ready))
    }

    @Test
    fun aNameIsNeverTwiceWhateverItsCase() {
        val taste = ready.copy(topArtists = listOf("odio"), recentTracks = listOf(track("Odio")), topTracks = emptyList())
        assertEquals(listOf("odio"), chooser.choose(taste))
    }

    @Test
    fun theListIsCappedAtTheLimit() {
        val many = ready.copy(topArtists = (1..50).map { "Artist $it" })
        assertEquals(5, chooser.choose(many, limit = 5).size)
        assertEquals(TasteHintChooser.defaultLimit, chooser.choose(many).size)
    }

    @Test
    fun theBracketsAndTheVersionAreDroppedFromATitle() {
        val taste = MusicTaste(topTracks = listOf(track("Odio (feat. Drake)"), track("Dog Days Are Over - Remastered 2011")), status = TasteStatus.Ready)
        assertEquals(listOf("Odio", "Dog Days Are Over"), chooser.choose(taste))
    }

    @Test
    fun aSentenceForANameIsLeftOut() {
        val taste = MusicTaste(topArtists = listOf("a".repeat(TasteHintChooser.maxNameLength + 1), "Short"), status = TasteStatus.Ready)
        assertEquals(listOf("Short"), chooser.choose(taste))
    }

    @Test
    fun nothingIsChosenWhenTheMusicIsNotThereOrThePermissionIsMissing() {
        assertEquals(emptyList(), chooser.choose(MusicTaste()))
        assertEquals(emptyList(), chooser.choose(ready.copy(status = TasteStatus.NeedsLogin)))
    }
}
