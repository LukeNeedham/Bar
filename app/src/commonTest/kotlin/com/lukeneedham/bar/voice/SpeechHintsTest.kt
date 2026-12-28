package com.lukeneedham.bar.voice

import com.lukeneedham.bar.contacts.SavedContact
import com.lukeneedham.bar.voice.bike.BikeSettings
import com.lukeneedham.bar.voice.bike.ChatApp
import com.lukeneedham.bar.voice.bike.IntentParser
import com.lukeneedham.bar.voice.bike.IntentResult
import com.lukeneedham.bar.voice.bike.SpeechHints
import com.lukeneedham.bar.voice.taste.FakeTasteSource
import com.lukeneedham.bar.voice.taste.MusicTaste
import com.lukeneedham.bar.voice.taste.TasteStatus
import com.lukeneedham.bar.voice.taste.TasteTrack
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class SpeechHintsTest {

    private val book = """
        {
          "greetings": ["Hey", "Hi"],
          "commands": [
            { "action": "askLlm", "hints": ["Genie", "Clanker"], "say": ["[hey|hi] (genie|jenny|clanker) {question}"] },
            { "action": "setTimer", "hints": ["timer"], "say": ["timer {duration}"] },
            { "action": "pause", "say": ["pause"] }
          ]
        }
    """

    private fun hints(
        settings: BikeSettings = BikeSettings(),
        nicknames: Map<String, String> = emptyMap(),
        scope: kotlinx.coroutines.CoroutineScope,
        json: String = book,
    ) = SpeechHints(BikeModeTestRig.FakeSettings(settings), BikeModeTestRig.FakeNicknames(nicknames), scope, json)

    @Test
    fun theTriggerWordsAndTheCommandWordsComeFromTheBookAndNotTheOddSpellings() = runTest {
        val result = hints(scope = backgroundScope).refresh()
        assertEquals(listOf("Genie", "Clanker", "Hey", "Hi", "timer"), result)
    }

    @Test
    fun theNamesComeFromTheAliasesAndTheNicknamesAfterTheTriggerWords() = runTest {
        val settings = BikeSettings(aliasesText = "# people\njudith, judy = Judith Smith | 1 Example Road\nwork = Office")
        val result = hints(settings, mapOf("com.spotify.music" to "music, tunes"), backgroundScope).refresh()
        assertEquals(listOf("Genie", "Clanker", "judith", "judy", "work", "music", "tunes", "Hey", "Hi", "timer"), result)
    }

    @Test
    fun theNamesOfTheUsersAppsComeAfterTheOtherNamesForTheWishlistCommand() = runTest {
        val apps = BikeModeTestRig.FakeWishlistApps()
        val subject = SpeechHints(
            BikeModeTestRig.FakeSettings(BikeSettings(aliasesText = "judith = Judith Smith")),
            BikeModeTestRig.FakeNicknames(),
            backgroundScope,
            book,
            apps,
        )
        assertEquals(listOf("Genie", "Clanker", "judith", "LyricTutor", "FlagTutor", "LT Companion", "Bar", "Hey", "Hi", "timer"), subject.refresh())
    }

    @Test
    fun theNamesOfTheSavedContactsComeAfterTheAliasesWithTheirFirstNames() = runTest {
        val saved = BikeModeTestRig.FakeContactRepository()
        saved.save(SavedContact("+447700900123", "Abdul Karim", ChatApp.Signal))
        saved.save(SavedContact("+15551234567", "Sam", ChatApp.WhatsApp))
        val subject = SpeechHints(
            BikeModeTestRig.FakeSettings(BikeSettings(aliasesText = "judith = Judith Smith")),
            BikeModeTestRig.FakeNicknames(mapOf("com.spotify.music" to "tunes")),
            backgroundScope,
            book,
            contacts = saved,
        )
        assertEquals(listOf("Genie", "Clanker", "judith", "Abdul Karim", "Abdul", "Sam", "tunes", "Hey", "Hi", "timer"), subject.refresh())
    }

    @Test
    fun anAppListThatCannotBeHadLeavesTheOtherHints() = runTest {
        val apps = BikeModeTestRig.FakeWishlistApps(apps = null)
        val subject = SpeechHints(BikeModeTestRig.FakeSettings(), BikeModeTestRig.FakeNicknames(), backgroundScope, book, apps)
        assertEquals(listOf("Genie", "Clanker", "Hey", "Hi", "timer"), subject.refresh())
    }

    private val music = MusicTaste(
        topArtists = listOf("Romeo Santos", "Rosalía"),
        topTracks = listOf(TasteTrack("spotify:track:1", "Odio", "Romeo Santos")),
        status = TasteStatus.Ready,
    )

    @Test
    fun theNamesOfTheUsersMusicComeAfterTheGreetingsAndBeforeTheOtherCommandWords() = runTest {
        val subject = SpeechHints(BikeModeTestRig.FakeSettings(), BikeModeTestRig.FakeNicknames(), backgroundScope, book, taste = FakeTasteSource(music))
        assertEquals(listOf("Genie", "Clanker", "Hey", "Hi", "Romeo Santos", "Odio", "Rosalía", "timer"), subject.refresh())
    }

    @Test
    fun noMusicNamesWhenThePermissionIsMissing() = runTest {
        val source = FakeTasteSource(music.copy(status = TasteStatus.NeedsLogin))
        val subject = SpeechHints(BikeModeTestRig.FakeSettings(), BikeModeTestRig.FakeNicknames(), backgroundScope, book, taste = source)
        assertEquals(listOf("Genie", "Clanker", "Hey", "Hi", "timer"), subject.refresh())
    }

    @Test
    fun theMusicIsFetchedInTheBackgroundWhenTheHintsAreRefreshed() = runTest {
        val source = FakeTasteSource(music)
        SpeechHints(BikeModeTestRig.FakeSettings(), BikeModeTestRig.FakeNicknames(), backgroundScope, book, taste = source)
        settle()
        assertEquals(1, source.staleRefreshes)
    }

    @Test
    fun aWordIsNeverTwiceWhateverItsCase() = runTest {
        val result = hints(BikeSettings(aliasesText = "genie, Timer = Someone"), scope = backgroundScope).refresh()
        assertEquals(listOf("Genie", "Clanker", "timer", "Hey", "Hi"), result)
    }

    @Test
    fun theListIsCappedAndTheTriggerWordsStay() = runTest {
        val names = (1..100).joinToString(", ") { "name$it" }
        val result = hints(BikeSettings(aliasesText = "$names = Someone"), scope = backgroundScope).refresh()
        assertEquals(SpeechHints.maxWords, result.size)
        assertEquals(listOf("Genie", "Clanker", "name1"), result.take(3))
        assertTrue(result.joinToString(", ").length <= SpeechHints.maxCharacters)
    }

    @Test
    fun theListIsAlsoCappedByItsLength() = runTest {
        val long = "a".repeat(100)
        val result = hints(BikeSettings(aliasesText = (1..10).joinToString(", ") { "$long$it" } + " = Someone"), scope = backgroundScope).refresh()
        assertTrue(result.joinToString(", ").length <= SpeechHints.maxCharacters)
        assertEquals(listOf("Genie", "Clanker"), result.take(2))
    }

    @Test
    fun beforeTheNamesAreLoadedLatestHoldsTheBookWordsAndAfterwardsTheNames() = runTest {
        val subject = hints(BikeSettings(aliasesText = "judith = Judith Smith"), scope = backgroundScope)
        // Whether the background load has run yet depends on the dispatcher: either way the trigger words come first
        assertEquals(listOf("Genie", "Clanker"), subject.latest.take(2))
        settle()
        assertEquals(listOf("Genie", "Clanker", "judith", "Hey", "Hi", "timer"), subject.latest)
    }

    @Test
    fun everyTriggerWordOfTheRealBookIsAWordThatTheBookMatches() = runTest {
        val parser = IntentParser()
        val triggers = hints(scope = backgroundScope, json = com.lukeneedham.bar.voice.bike.CommandDefinitions.json).refresh().take(1)
        assertEquals(listOf("Genie"), triggers)
        triggers.forEach { word ->
            assertIs<IntentResult.Matched>(parser.parse("$word what is the capital of France"), "$word is a hint but not a trigger word")
        }
    }
}
