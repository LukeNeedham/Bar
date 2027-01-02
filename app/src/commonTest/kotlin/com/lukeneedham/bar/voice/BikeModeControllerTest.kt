package com.lukeneedham.bar.voice

import com.lukeneedham.bar.contacts.SavedContact
import com.lukeneedham.bar.voice.bike.BikeModeState
import com.lukeneedham.bar.voice.bike.ChatApp
import com.lukeneedham.bar.voice.bike.ChatLink
import com.lukeneedham.bar.voice.bike.Phrase
import com.lukeneedham.bar.voice.llm.LlmRoute
import com.lukeneedham.bar.voice.songs.SongCandidate
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest

class BikeModeControllerTest {

    @Test
    fun itDoesNotStartWithoutAWiredHeadset() = runTest {
        val rig = BikeModeTestRig(backgroundScope, isHeadsetConnected = false)
        assertFalse(rig.controller.enter())
        assertEquals(BikeModeState.Inactive, rig.controller.state.value)
    }

    @Test
    fun theButtonRecordsThenPausesTheMusic() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        assertEquals(BikeModeState.IdleMusic, rig.controller.state.value)

        rig.controller.onTrigger()
        assertEquals(BikeModeState.Recording, rig.controller.state.value)
        assertTrue(rig.focus.isHeld)

        rig.controller.onTrigger()
        assertTrue(rig.speech.stopRequested)
        rig.speech.result.complete("Pause the music")
        settle()

        assertEquals(listOf("pause"), rig.music.calls)
        assertEquals(BikeModeState.IdleMusic, rig.controller.state.value)
        assertFalse(rig.focus.isHeld)
    }

    @Test
    fun aCommandListeningStartsWithTheHints() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        settle()
        rig.controller.enter()

        rig.controller.onTrigger()
        assertEquals(rig.speechHints.latest, rig.speech.startedWith.single())
        assertEquals("Genie", rig.speech.startedWith.single().first())
    }

    @Test
    fun aShortPressOnlyTogglesTheMusicAndDoesNotRecord() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onShortPress()
        settle()
        assertEquals(listOf("toggle"), rig.music.calls)
        assertEquals(BikeModeState.IdleMusic, rig.controller.state.value)
    }

    @Test
    fun theExitProgressIsKeptWhileBikeModeRunsAndClearedWhenItEnds() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.onExitProgress(0.5f)
        assertEquals(0f, rig.controller.exitProgress.value)
        rig.controller.enter()
        rig.controller.onExitProgress(0.5f)
        assertEquals(0.5f, rig.controller.exitProgress.value)
        rig.controller.exit()
        assertEquals(0f, rig.controller.exitProgress.value)
    }

    @Test
    fun twoQuickPressesSkipToTheNextSong() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onShortPress()
        advanceTimeBy(100)
        rig.controller.onShortPress()
        settle()
        assertEquals(listOf("next"), rig.music.calls)
    }

    @Test
    fun threeQuickPressesGoToThePreviousSong() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        repeat(3) {
            rig.controller.onShortPress()
            advanceTimeBy(100)
        }
        settle()
        assertEquals(listOf("previous"), rig.music.calls)
    }

    @Test
    fun slowPressesAreSeparateTaps() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onShortPress()
        advanceTimeBy(1000)
        rig.controller.onShortPress()
        settle()
        assertEquals(listOf("toggle", "toggle"), rig.music.calls)
    }

    @Test
    fun restartingTheSongIsItsOwnCommand() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        for (phrase in listOf("restart the song", "restart current song", "play this song again")) {
            rig.controller.onTrigger()
            rig.speech.result.complete(phrase)
            settle()
        }
        assertEquals(listOf("restart", "restart", "restart"), rig.music.calls)
    }

    @Test
    fun aShortPressWhileRecordingChangesNothing() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.controller.onShortPress()
        assertEquals(BikeModeState.Recording, rig.controller.state.value)
        assertEquals(emptyList(), rig.music.calls)
    }

    @Test
    fun skippingAndVolumeAreDoneAfterTheMusicComesBack() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        for (phrase in listOf("skip song", "previous song", "volume up", "turn it down", "much louder", "a lot quieter")) {
            rig.controller.onTrigger()
            rig.speech.result.complete(phrase)
            settle()
        }
        assertEquals(listOf("next", "previous", "volume up 1", "volume down 1", "volume up 5", "volume down 5"), rig.music.calls)
    }

    @Test
    fun aPlayRequestAsksTheMusicApp() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("play Daft Punk")
        settle()
        assertEquals(listOf("search daft punk", "play Daft Punk"), rig.music.calls)
    }

    @Test
    fun aPlayArtistRequestSearchesOnlyArtists() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("play artist Daft Punk")
        settle()
        assertEquals(listOf("search artist daft punk", "play Daft Punk"), rig.music.calls)
    }

    @Test
    fun playAnythingPlaysASongOfTheListeningWithoutSearching() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.taste.taste = com.lukeneedham.bar.voice.taste.MusicTaste(
            recentTracks = listOf(com.lukeneedham.bar.voice.taste.TasteTrack("spotify:track:9", "Hello", "Adele")),
            status = com.lukeneedham.bar.voice.taste.TasteStatus.Ready,
        )
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("play anything")
        settle()
        assertEquals(listOf("play Hello"), rig.music.calls)
    }

    @Test
    fun whenTwoSongsAreAsCloseItAsksAndPlaysTheOneAnsweredWith() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.music.candidates = listOf(
            SongCandidate("spotify:track:1", "Hello", "Adele"),
            SongCandidate("spotify:track:2", "Hello", "Lionel Richie"),
        )
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("play hello")
        settle()
        assertEquals(listOf(Phrase.SongChoice), rig.speaker.said)
        assertEquals(listOf("search hello"), rig.music.calls)

        rig.controller.onTrigger()
        rig.speech.result.complete("the second one")
        settle()
        assertEquals(listOf("search hello", "play Hello"), rig.music.calls)
        assertEquals(BikeModeState.IdleMusic, rig.controller.state.value)
    }

    @Test
    fun sayingNoToTheQuestionPlaysNothing() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.music.candidates = listOf(
            SongCandidate("spotify:track:1", "Hello", "Adele"),
            SongCandidate("spotify:track:2", "Hello", "Lionel Richie"),
        )
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("play hello")
        settle()
        rig.controller.onTrigger()
        rig.speech.result.complete("no")
        settle()
        assertEquals(listOf("search hello"), rig.music.calls)
        assertEquals(listOf(Phrase.SongChoice, Phrase.Cancelled), rig.speaker.said)
    }

    @Test
    fun aNavigationRequestOpensBicycleDirectionsToTheAddressOfTheAlias() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.settings.value = rig.settings.value.copy(aliasesText = "judith = Judith Smith | 1 Example Road")
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("navigate to Judith's house")
        settle()
        assertEquals(listOf("1 Example Road"), rig.navigation.destinations)
        assertEquals(listOf(Phrase.Navigating), rig.speaker.said)
    }

    @Test
    fun aMessageRequestOpensTheChatInTheAppSetForThePerson() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.settings.value = rig.settings.value.copy(aliasesText = "abdul = Abdul Karim | | signal +44 7700 900-123")
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("message Abdul")
        settle()
        assertEquals(listOf(ChatLink(ChatApp.Signal, "+447700900123")), rig.chats.opened)
        assertEquals(listOf(Phrase.OpeningChat), rig.speaker.said)
    }

    @Test
    fun aMessageRequestOpensTheChatOfASavedContactByFirstName() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.savedContacts.save(SavedContact("+447700900123", "Abdul Karim", ChatApp.WhatsApp))
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("message Abdul")
        settle()
        assertEquals(listOf(ChatLink(ChatApp.WhatsApp, "+447700900123")), rig.chats.opened)
    }

    @Test
    fun anAliasWithAChatWinsOverASavedContact() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.savedContacts.save(SavedContact("+447700900123", "Abdul Karim", ChatApp.WhatsApp))
        rig.settings.value = rig.settings.value.copy(aliasesText = "abdul = Abdul Karim | | signal +15551234567")
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("message Abdul")
        settle()
        assertEquals(listOf(ChatLink(ChatApp.Signal, "+15551234567")), rig.chats.opened)
    }

    @Test
    fun aCallRequestCallsInTheAppSetForThePerson() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.savedContacts.save(SavedContact("+447700900123", "Abdul Karim", ChatApp.WhatsApp))
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("call Abdul")
        settle()
        assertEquals(listOf(ChatLink(ChatApp.WhatsApp, "+447700900123")), rig.chats.called)
        assertEquals(emptyList(), rig.chats.opened)
        assertEquals(listOf(Phrase.CallingContact), rig.speaker.said)
    }

    @Test
    fun aCallRequestSaysSoWhenTheCallCannotStart() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.savedContacts.save(SavedContact("+447700900123", "Abdul Karim", ChatApp.Signal))
        rig.chats.callWorks = false
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("call Abdul")
        settle()
        assertEquals(listOf(Phrase.CallFailed), rig.speaker.said)
    }

    @Test
    fun aCallRequestForSomeoneWithoutAChatSaysSo() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("call Abdul")
        settle()
        assertEquals(emptyList(), rig.chats.called)
        assertEquals(listOf(Phrase.NoChat), rig.speaker.said)
    }

    @Test
    fun aMessageRequestForSomeoneWithoutAChatSaysSo() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("message Abdul")
        settle()
        assertEquals(emptyList(), rig.chats.opened)
        assertEquals(listOf(Phrase.NoChat), rig.speaker.said)
    }

    @Test
    fun aMessageRequestSaysSoWhenTheAppWillNotOpen() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.settings.value = rig.settings.value.copy(aliasesText = "abdul = Abdul Karim | | whatsapp +447700900123")
        rig.chats.works = false
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("message Abdul")
        settle()
        assertEquals(listOf(Phrase.ChatFailed), rig.speaker.said)
    }

    @Test
    fun anOpenAppRequestOpensTheApp() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("open Spotify")
        settle()
        assertEquals(listOf("spotify"), rig.apps.opened)
        assertEquals(listOf(Phrase.OpeningApp), rig.speaker.said)
    }

    @Test
    fun theCurrentTimeIsReadOnATwelveHourClockWithoutAmOrPm() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("what's the current time")
        settle()
        assertEquals(listOf(Phrase.CurrentTime), rig.speaker.said)
        assertEquals(listOf<List<Any>>(listOf("1:22")), rig.speaker.args)
    }

    @Test
    fun theCurrentDateAndWeekdayAreRead() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        for (question in listOf("what's the date today", "what day is it")) {
            rig.controller.onTrigger()
            rig.speech.result.complete(question)
            settle()
        }
        assertEquals(listOf(Phrase.CurrentDate, Phrase.CurrentWeekday), rig.speaker.said)
        assertEquals(listOf<List<Any>>(listOf("12th of November"), listOf("Thursday")), rig.speaker.args)
    }

    @Test
    fun aTimerIsSetInTheClockAppAndConfirmed() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("set a timer for an hour and a half")
        settle()
        assertEquals(listOf("timer 5400"), rig.clock.calls)
        assertEquals(listOf(Phrase.TimerSet), rig.speaker.said)
        assertEquals(listOf<List<Any>>(listOf("1 hour and 30 minutes")), rig.speaker.args)
    }

    @Test
    fun anAlarmWithoutAmOrPmIsTheNextTimeOnTheClock() = runTest {
        val rig = BikeModeTestRig(backgroundScope) // It is 13:22
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("set an alarm for 7:30")
        settle()
        assertEquals(listOf("alarm 19:30"), rig.clock.calls)
        assertEquals(listOf(Phrase.AlarmSet), rig.speaker.said)
        assertEquals(listOf<List<Any>>(listOf("7:30 PM")), rig.speaker.args)
    }

    @Test
    fun timersAndAlarmsAreCancelled() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        for (request in listOf("cancel the timer", "cancel the alarm")) {
            rig.controller.onTrigger()
            rig.speech.result.complete(request)
            settle()
        }
        assertEquals(listOf("cancel timer", "cancel alarm"), rig.clock.calls)
        assertEquals(listOf(Phrase.TimerCancelled, Phrase.AlarmCancelled), rig.speaker.said)
    }

    @Test
    fun theNextAlarmThatIsOnIsRead() = runTest {
        val rig = BikeModeTestRig(backgroundScope) // It is 13:22 on the 12th
        rig.controller.enter()
        val alarms = listOf(null, LocalDateTime(2026, 11, 12, 19, 0), LocalDateTime(2026, 11, 13, 7, 30), LocalDateTime(2026, 11, 16, 6, 5))
        for (alarm in alarms) {
            rig.clock.next = alarm
            rig.controller.onTrigger()
            rig.speech.result.complete("what alarms do I have")
            settle()
        }
        assertEquals(listOf(Phrase.NoAlarms, Phrase.NextAlarm, Phrase.NextAlarm, Phrase.NextAlarm), rig.speaker.said)
        assertEquals(listOf<List<Any>>(listOf(), listOf("7:00 PM"), listOf("7:30 AM tomorrow"), listOf("6:05 AM on Monday")), rig.speaker.args)
    }

    @Test
    fun theAlarmsAreOpenedInTheClockApp() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("show my alarms")
        settle()
        assertEquals(listOf("show alarms"), rig.clock.calls)
        assertEquals(listOf(Phrase.ShowingAlarms), rig.speaker.said)
    }

    @Test
    fun aMissingClockAppIsSaid() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.clock.works = false
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("set a timer for 5 minutes")
        settle()
        assertEquals(listOf(Phrase.ClockFailed), rig.speaker.said)
    }

    @Test
    fun aNoteIsSavedAndConfirmed() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("make a note buy an inner tube")
        settle()
        assertEquals(listOf("buy an inner tube"), rig.notes.added)
        assertEquals(listOf(Phrase.NoteSaved), rig.speaker.said)
    }

    @Test
    fun theLanguageModelIsAskedWithATriggerWord() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("Genie what is the weather like")
        settle()
        assertEquals(listOf("what is the weather like"), rig.llm.routed)
        assertEquals(listOf("It is sunny."), rig.speaker.texts)
    }

    @Test
    fun aQuestionWithTheTriggerWordThatFitsABookPhraseStillGoesToTheLanguageModel() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("Genie go to sleep")
        settle()
        assertEquals(listOf("go to sleep"), rig.llm.routed)
        assertEquals(emptyList(), rig.navigation.destinations)
    }

    @Test
    fun theTriggerWordAlsoRunsTheToolThatTheModelCalls() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.llm.route = LlmRoute.ToolCall("current_time", "{}")
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("hey Genie what is the time right now please")
        settle()
        // "please" is a polite word: it is cut off before the phrase is matched
        assertEquals(listOf("what is the time right now"), rig.llm.routed)
        assertEquals(listOf(Phrase.CurrentTime), rig.speaker.said)
    }

    @Test
    fun theTriggerWordWithNoModelSetUpSaysSo() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.llm.route = LlmRoute.NotConfigured
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("Genie how far is the moon")
        settle()
        assertEquals(listOf(Phrase.LlmNotConfigured), rig.speaker.said)
    }

    @Test
    fun aTranscriptThatFitsNoCommandAsksTheLanguageModelWhichAnswersInWords() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("what is the weather like")
        settle()
        assertEquals(listOf("what is the weather like"), rig.llm.routed)
        assertEquals(listOf("It is sunny."), rig.speaker.texts)
    }

    @Test
    fun aTranscriptThatFitsNoCommandRunsTheToolThatTheLanguageModelCalls() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.llm.route = LlmRoute.ToolCall("pause_music", "{}")
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("could you stop the tunes for a moment")
        settle()
        assertEquals(listOf("could you stop the tunes for a moment"), rig.llm.routed)
        assertEquals(listOf("pause"), rig.music.calls)
        assertEquals(emptyList(), rig.speaker.texts)
    }

    @Test
    fun aToolThatIsNotKnownIsNotUnderstood() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.llm.route = LlmRoute.ToolCall("launch_rocket", "{}")
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("do something odd")
        settle()
        assertEquals(listOf(Phrase.NotUnderstood), rig.speaker.said)
    }

    @Test
    fun withNoLanguageModelSetUpAnUnmatchedTranscriptIsNotUnderstood() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.llm.route = LlmRoute.NotConfigured
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("what is the weather like")
        settle()
        assertEquals(listOf(Phrase.NotUnderstood), rig.speaker.said)
    }

    @Test
    fun aFailedLanguageModelCallIsSaidSo() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.llm.route = LlmRoute.Failed
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("what is the weather like")
        settle()
        assertEquals(listOf(Phrase.LlmFailed), rig.speaker.said)
    }

    @Test
    fun saidNewTopicEndsTheConversation() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("let's switch to something different")
        settle()
        assertEquals(1, rig.llm.newConversations)
        assertEquals(listOf(Phrase.NewConversation), rig.speaker.said)
        assertEquals(emptyList(), rig.llm.routed)
    }

    @Test
    fun theLanguageModelCanEndTheConversationToo() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.llm.route = LlmRoute.ToolCall("new_conversation", "{}")
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("can we talk about something completely different now")
        settle()
        assertEquals(1, rig.llm.newConversations)
    }

    @Test
    fun endingBikeModeEndsTheConversation() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.exit()
        assertEquals(1, rig.llm.newConversations)
    }

    @Test
    fun aMatchedCommandNeverAsksTheLanguageModelToRoute() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("Pause the music")
        settle()
        assertEquals(emptyList(), rig.llm.routed)
        assertEquals(listOf("pause"), rig.music.calls)
    }

    @Test
    fun holdingTheButtonWhileItSpeaksCutsItOffAndRecordsAgain() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.speaker.speaking = kotlinx.coroutines.CompletableDeferred()
        rig.controller.enter()
        rig.controller.onTrigger()
        rig.speech.result.complete("what's the current time")
        settle()
        assertEquals(BikeModeState.ExecutingAction, rig.controller.state.value)

        rig.controller.onTrigger()

        assertEquals(1, rig.speaker.stopCount)
        assertEquals(BikeModeState.Recording, rig.controller.state.value)
        assertTrue(rig.focus.isHeld)
        // The new recording is a fresh one, not the finished one
        assertFalse(rig.speech.result.isCompleted)

        rig.speaker.speaking = null
        rig.speech.result.complete("pause the music")
        settle()
        assertEquals(listOf("pause"), rig.music.calls)
        assertEquals(BikeModeState.IdleMusic, rig.controller.state.value)
    }

    @Test
    fun unpluggingTheHeadsetEndsBikeModeFromAnyState() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.controller.enter()
        rig.controller.onTrigger()
        assertEquals(BikeModeState.Recording, rig.controller.state.value)

        rig.headset.onUnplugged?.invoke()

        assertEquals(BikeModeState.Inactive, rig.controller.state.value)
        assertFalse(rig.focus.isHeld)
        // A second unplug changes nothing
        rig.controller.exit()
        assertEquals(BikeModeState.Inactive, rig.controller.state.value)
    }
}
