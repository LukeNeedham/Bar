package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.Phrase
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
    fun nothingHeardIsSaidSo() = runTest {
        val rig = BikeModeTestRig(backgroundScope)
        rig.session.onMicTap()
        rig.speech.result.complete(null)
        advanceUntilIdle()

        assertEquals(listOf(Phrase.NotUnderstood), rig.speaker.said)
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
    fun aVoiceMessageIsRecordedUntilTheNextTapAndKept() = runTest {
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
        assertEquals(RecordedMessage(path = "kept/message.m4a", durationMs = 4_000), rig.session.lastMessage.value)
        assertEquals(listOf(Phrase.RecordingFor, Phrase.MessageRecorded), rig.speaker.said)
        assertEquals(VoiceSessionState.Idle, rig.session.state.value)
        assertFalse(rig.focus.isHeld)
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

        assertEquals(null, rig.session.lastMessage.value)
        assertEquals(listOf(tooShort), rig.recorder.discarded)
        assertEquals(Phrase.MessageTooShort, rig.speaker.said.last())
    }
}
