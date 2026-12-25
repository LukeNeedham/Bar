package com.lukeneedham.bar.voice.dictation

import com.lukeneedham.bar.voice.BikeModeTestRig
import com.lukeneedham.bar.voice.settle
import com.lukeneedham.bar.voice.bike.SpeechToText
import com.lukeneedham.bar.voice.notes.ClipboardGateway
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest

class DictationSessionTest {

    private class FakeSpeech : SpeechToText {
        var result = CompletableDeferred<String?>()
        var stopRequested = false
        val startedWith = mutableListOf<List<String>>()
        override fun start(hints: List<String>) {
            startedWith += hints
            result = CompletableDeferred()
        }

        override suspend fun awaitResult(): String? = result.await()
        override fun stopListening() {
            stopRequested = true
        }

        override fun cancel() {
            result.complete(null)
        }
    }

    private class FakeFields(var focused: FieldRef?) : FieldInserter {
        val inserted = mutableListOf<String>()
        override fun focusedField() = focused
        override fun insert(field: FieldRef, text: String): Boolean {
            inserted += text
            return true
        }
    }

    private class FakeClipboard : ClipboardGateway {
        val copied = mutableListOf<String>()
        override fun copy(text: String) {
            copied += text
        }
    }

    private object NoStyler : DictationStyler {
        override suspend fun restyle(text: String, prompt: String): String? = null
    }

    private val field = FieldRef("a")

    @Test
    fun theTapThatEndsTheListeningShowsWorkingAtOnceAndASecondTapChangesNothing() = runTest {
        val speech = FakeSpeech()
        val fields = FakeFields(field)
        val session = DictationSession(speech, fields, FakeClipboard(), DictationCleaner(NoStyler, BikeModeTestRig.FakeSettings()), backgroundScope)
        session.onTap()
        assertEquals(DictationPhase.Listening, session.state.value.phase)

        session.onTap()
        assertEquals(DictationPhase.Working, session.state.value.phase)

        // A second tap while the transcript is awaited does nothing, and the text still goes in
        session.onTap()
        assertEquals(DictationPhase.Working, session.state.value.phase)
        speech.result.complete("open Spotify")
        settle()
        assertEquals(listOf("open Spotify"), fields.inserted)
        assertEquals(DictationPhase.Idle, session.state.value.phase)
    }

    @Test
    fun dictationListensWithNoHintsBecauseItTypesWhatIsSaid() = runTest {
        val speech = FakeSpeech()
        val session = DictationSession(speech, FakeFields(field), FakeClipboard(), DictationCleaner(NoStyler, BikeModeTestRig.FakeSettings()), backgroundScope)

        session.onTap()

        assertEquals(listOf(emptyList<String>()), speech.startedWith)
    }

    @Test
    fun theTranscriptGoesIntoTheFocusedField() = runTest {
        val speech = FakeSpeech()
        val fields = FakeFields(field)
        val clipboard = FakeClipboard()
        val session = DictationSession(speech, fields, clipboard, DictationCleaner(NoStyler, BikeModeTestRig.FakeSettings()), backgroundScope)

        session.onTap()
        assertEquals(DictationPhase.Listening, session.state.value.phase)
        session.onTap()
        assertTrue(speech.stopRequested)
        speech.result.complete("open Spotify")
        settle()

        assertEquals(listOf("open Spotify"), fields.inserted)
        assertEquals(emptyList(), clipboard.copied)
        assertEquals(DictationPhase.Idle, session.state.value.phase)
    }

    @Test
    fun aFieldThatLostTheFocusGetsNothingAndTheTextIsCopied() = runTest {
        val speech = FakeSpeech()
        val fields = FakeFields(field)
        val clipboard = FakeClipboard()
        val session = DictationSession(speech, fields, clipboard, DictationCleaner(NoStyler, BikeModeTestRig.FakeSettings()), backgroundScope)

        session.onTap()
        fields.focused = FieldRef("b")
        speech.result.complete("hello")
        settle()

        assertEquals(emptyList(), fields.inserted)
        assertEquals(listOf("hello"), clipboard.copied)
    }

    @Test
    fun noFieldAtTheStartMeansTheClipboard() = runTest {
        val speech = FakeSpeech()
        val fields = FakeFields(null)
        val clipboard = FakeClipboard()
        val session = DictationSession(speech, fields, clipboard, DictationCleaner(NoStyler, BikeModeTestRig.FakeSettings()), backgroundScope)

        session.onTap()
        fields.focused = field
        speech.result.complete("hello")
        settle()

        assertEquals(listOf("hello"), clipboard.copied)
    }

    @Test
    fun cancellingInsertsNothing() = runTest {
        val speech = FakeSpeech()
        val fields = FakeFields(field)
        val session = DictationSession(speech, fields, FakeClipboard(), DictationCleaner(NoStyler, BikeModeTestRig.FakeSettings()), backgroundScope)

        session.onTap()
        session.cancel()
        settle()

        assertEquals(emptyList(), fields.inserted)
        assertEquals(DictationPhase.Idle, session.state.value.phase)
    }
}
