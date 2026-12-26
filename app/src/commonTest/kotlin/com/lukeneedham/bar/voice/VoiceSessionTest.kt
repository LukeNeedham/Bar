package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.BikeSettings
import com.lukeneedham.bar.voice.bike.Phrase
import com.lukeneedham.bar.voice.llm.LlmRoute
import com.lukeneedham.bar.voice.bike.RecordedMessage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class VoiceSessionTest {

    @Test
    fun theMicListensThenRunsTheCommand() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.session.onMicTap()
        assertEquals(VoiceSessionState.Listening, rig.session.state.value)
        assertTrue(rig.focus.isHeld)

        rig.session.onMicTap()
        assertTrue(rig.speech.stopRequested)
        rig.speech.result.complete("Pause the music")
        settle()

        assertEquals(listOf("pause"), rig.music.calls)
        assertEquals(VoiceSessionState.Idle, rig.session.state.value)
        assertFalse(rig.focus.isHeld)
    }

    @Test
    fun theTapThatEndsTheListeningShowsWorkingAtOnceAndNotWhenTheAnswerIsBack() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.session.onMicTap()
        assertEquals(VoiceSessionState.Listening, rig.session.state.value)

        rig.session.onMicTap()

        // The speech model has not answered yet: it is no longer listening
        assertTrue(rig.speech.stopRequested)
        assertEquals(VoiceSessionState.Working, rig.session.state.value)

        rig.speech.result.complete("Pause the music")
        settle()
        assertEquals(VoiceSessionState.Idle, rig.session.state.value)
    }

    @Test
    fun theMicStartsListeningWithTheHints() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.settings.value = BikeSettings(aliasesText = "judith = Judith Smith")
        settle()
        rig.session.onMicTap()
        val hints = rig.speech.startedWith.single()
        assertEquals("Genie", hints.first())
        assertTrue("Spotify" in hints)
        settle()
        // The names are loaded for the next listening
        rig.speech.result.complete(null)
        settle()
        rig.session.onMicTap()
        assertTrue("judith" in rig.speech.startedWith.last())
    }

    @Test
    fun nothingHeardIsSaidSo() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.session.onMicTap()
        rig.speech.result.complete(null)
        settle()

        assertEquals(listOf(Phrase.NotUnderstood), rig.speaker.said)
        assertEquals(VoiceSessionState.Idle, rig.session.state.value)
    }

    @Test
    fun aTranscriptThatFitsNoCommandAsksTheLanguageModelToPickAToolAndRunsIt() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.llm.route = LlmRoute.ToolCall("current_time", "{}")
        rig.session.onMicTap()
        rig.speech.result.complete("how late is it")
        settle()

        assertEquals(listOf("how late is it"), rig.llm.routed)
        assertEquals(listOf(Phrase.CurrentTime), rig.speaker.said)
        assertEquals(VoiceSessionState.Idle, rig.session.state.value)
    }

    @Test
    fun aTapWhileItIsWorkingCutsItShort() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.speaker.speaking = kotlinx.coroutines.CompletableDeferred()
        rig.session.onMicTap()
        rig.speech.result.complete("What time is it")
        settle()
        assertEquals(VoiceSessionState.Working, rig.session.state.value)

        rig.session.onMicTap()
        assertEquals(VoiceSessionState.Idle, rig.session.state.value)
        assertEquals(1, rig.speaker.stopCount)
        assertFalse(rig.focus.isHeld)
    }

    @Test
    fun aVoiceMessageIsRecordedUntilTheNextTap() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.recorder.next = RecordedMessage(path = "message.m4a", durationMs = 4_000)
        rig.session.onMicTap()
        rig.speech.result.complete("Send a voice message to Judith")
        settle()

        assertEquals(VoiceSessionState.Recording, rig.session.state.value)
        assertTrue(rig.recorder.isRecording)
        assertTrue(rig.focus.isHeld)
        assertEquals(listOf(Phrase.RecordingFor), rig.speaker.said)

        rig.session.onMicTap()
        settle()

        assertFalse(rig.recorder.isRecording)
        assertEquals(listOf(Phrase.RecordingFor, Phrase.MessageRecorded), rig.speaker.said)
        assertEquals(VoiceSessionState.Idle, rig.session.state.value)
        assertFalse(rig.focus.isHeld)
    }

    @Test
    fun theRecordedMessageIsSentWhenTheAnswerIsSend() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.recorder.next = RecordedMessage(path = "message.m4a", durationMs = 4_000)
        rig.session.onMicTap()
        rig.speech.result.complete("Send a voice message to Judith")
        settle()
        rig.session.onMicTap()
        settle()

        // The next listening is for the answer, not for a command
        rig.session.onMicTap()
        assertEquals(VoiceSessionState.Listening, rig.session.state.value)
        rig.speech.result.complete("send it")
        settle()

        assertEquals(listOf("judith" to "message.m4a"), rig.signal.sent)
        assertEquals(listOf(Phrase.RecordingFor, Phrase.MessageRecorded, Phrase.Sending, Phrase.Sent), rig.speaker.said)
        assertEquals(VoiceSessionState.Idle, rig.session.state.value)
    }

    @Test
    fun theRecordedMessageIsDroppedWhenTheAnswerIsCancel() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val message = RecordedMessage(path = "message.m4a", durationMs = 4_000)
        rig.recorder.next = message
        rig.session.onMicTap()
        rig.speech.result.complete("Send a voice message to Judith")
        settle()
        rig.session.onMicTap()
        settle()
        rig.session.onMicTap()
        rig.speech.result.complete("cancel")
        settle()

        assertTrue(rig.signal.sent.isEmpty())
        assertEquals(listOf(message), rig.recorder.discarded)
        assertEquals(Phrase.Cancelled, rig.speaker.said.last())
    }

    @Test
    fun aVoiceMessageThatIsTooShortIsDropped() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        val tooShort = RecordedMessage(path = "message.m4a", durationMs = 300)
        rig.recorder.next = tooShort
        rig.session.onMicTap()
        rig.speech.result.complete("Send a voice message to Judith")
        settle()
        rig.session.onMicTap()
        settle()

        assertEquals(listOf(tooShort), rig.recorder.discarded)
        assertEquals(Phrase.MessageTooShort, rig.speaker.said.last())
        // Nothing waits for an answer: the next tap listens for a command again
        rig.session.onMicTap()
        rig.speech.result.complete("Pause the music")
        settle()
        assertEquals(listOf("pause"), rig.music.calls)
    }

    @Test
    fun aWishlistItemIsDictatedAddedAndTheQuestionIsAnsweredByTheNextListening() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.session.onMicTap()
        rig.speech.result.complete("New wishlist item for Lyric Tutor")
        settle()

        // It listens at once for the item, which the next tap ends
        assertEquals(VoiceSessionState.Listening, rig.session.state.value)
        assertEquals(listOf(Phrase.WishlistDictate), rig.speaker.said)
        assertTrue(rig.focus.isHeld)

        rig.session.onMicTap()
        rig.speech.result.complete("I want it to show the back button in pink")
        settle()

        assertEquals(VoiceSessionState.Idle, rig.session.state.value)
        assertEquals("LukeNeedham/LyricTutor", rig.gateway.submitted.single().repo)
        assertEquals(listOf(Phrase.WishlistDictate, Phrase.WishlistAdded), rig.speaker.said)
        assertTrue(rig.wishlist.hasPending)

        // The question is still there to be answered, whatever became of its words in the bar
        rig.session.onMicTap()
        assertTrue(rig.speech.startedWith.last().isEmpty())
        rig.speech.result.complete("yes")
        settle()

        assertEquals(1, rig.wishlistLauncher.started.size)
        assertEquals(Phrase.WishlistStarting, rig.speaker.said.last())
        assertEquals(VoiceSessionState.Idle, rig.session.state.value)
        assertFalse(rig.wishlist.hasPending)
    }

    @Test
    fun anItemSaidWithTheAppNameIsAddedAtOnce() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.session.onMicTap()
        rig.speech.result.complete("New wishlist item for Lyric Tutor, I want it to show the back button in pink")
        settle()

        assertEquals(VoiceSessionState.Idle, rig.session.state.value)
        assertEquals("i want it to show the back button in pink", rig.gateway.submitted.single().text)
        assertEquals(listOf(Phrase.WishlistAdded), rig.speaker.said)
    }

    @Test
    fun theLanguageModelCanAddAWishlistItemToo() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.llm.route = LlmRoute.ToolCall("add_wishlist_item", """{"app":"Flag Tutor","text":"a dark mode"}""")
        rig.session.onMicTap()
        rig.speech.result.complete("put a dark mode on my flag app")
        settle()

        assertEquals("LukeNeedham/FlagTutor", rig.gateway.submitted.single().repo)
        assertEquals("a dark mode", rig.gateway.submitted.single().text)
    }

    @Test
    fun cancellingDropsAWishlistItemThatWaitsForItsWords() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.session.onMicTap()
        rig.speech.result.complete("New wishlist item for Lyric Tutor")
        settle()
        assertTrue(rig.wishlist.hasPending)

        rig.session.cancel()

        assertFalse(rig.wishlist.hasPending)
        assertEquals(VoiceSessionState.Idle, rig.session.state.value)
    }
}
