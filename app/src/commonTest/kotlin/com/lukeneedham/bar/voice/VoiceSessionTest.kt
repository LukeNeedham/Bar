package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.BikeSettings
import com.lukeneedham.bar.voice.bike.Phrase
import com.lukeneedham.bar.voice.llm.LlmRoute
import com.lukeneedham.bar.voice.bike.RecordedMessage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.advanceUntilIdle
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
        advanceUntilIdle()

        assertEquals(listOf("pause"), rig.music.calls)
        assertEquals(VoiceSessionState.Idle, rig.session.state.value)
        assertFalse(rig.focus.isHeld)
    }

    @Test
    fun theMicStartsListeningWithTheHints() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.settings.value = BikeSettings(aliasesText = "judith = Judith Smith")
        advanceUntilIdle()
        rig.session.onMicTap()
        val hints = rig.speech.startedWith.single()
        assertEquals("Genie", hints.first())
        assertTrue("Spotify" in hints)
        advanceUntilIdle()
        // The names are loaded for the next listening
        rig.speech.result.complete(null)
        advanceUntilIdle()
        rig.session.onMicTap()
        assertTrue("judith" in rig.speech.startedWith.last())
    }

    @Test
    fun nothingHeardIsSaidSo() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.session.onMicTap()
        rig.speech.result.complete(null)
        advanceUntilIdle()

        assertEquals(listOf(Phrase.NotUnderstood), rig.speaker.said)
        assertEquals(VoiceSessionState.Idle, rig.session.state.value)
    }

    @Test
    fun aTranscriptThatFitsNoCommandAsksTheLanguageModelToPickAToolAndRunsIt() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.llm.route = LlmRoute.ToolCall("current_time", "{}")
        rig.session.onMicTap()
        rig.speech.result.complete("how late is it")
        advanceUntilIdle()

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
        advanceUntilIdle()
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
        advanceUntilIdle()

        assertEquals(VoiceSessionState.Recording, rig.session.state.value)
        assertTrue(rig.recorder.isRecording)
        assertTrue(rig.focus.isHeld)
        assertEquals(listOf(Phrase.RecordingFor), rig.speaker.said)

        rig.session.onMicTap()
        advanceUntilIdle()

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
        advanceUntilIdle()
        rig.session.onMicTap()
        advanceUntilIdle()

        // The next listening is for the answer, not for a command
        rig.session.onMicTap()
        assertEquals(VoiceSessionState.Listening, rig.session.state.value)
        rig.speech.result.complete("send it")
        advanceUntilIdle()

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
        advanceUntilIdle()
        rig.session.onMicTap()
        advanceUntilIdle()
        rig.session.onMicTap()
        rig.speech.result.complete("cancel")
        advanceUntilIdle()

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
        advanceUntilIdle()
        rig.session.onMicTap()
        advanceUntilIdle()

        assertEquals(listOf(tooShort), rig.recorder.discarded)
        assertEquals(Phrase.MessageTooShort, rig.speaker.said.last())
        // Nothing waits for an answer: the next tap listens for a command again
        rig.session.onMicTap()
        rig.speech.result.complete("Pause the music")
        advanceUntilIdle()
        assertEquals(listOf("pause"), rig.music.calls)
    }
}
