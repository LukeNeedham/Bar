package com.lukeneedham.bar.voice.dictation

import com.lukeneedham.bar.voice.bike.SpeechToText
import com.lukeneedham.bar.voice.notes.ClipboardGateway
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

class DictationSessionTest {

    private class FakeSpeech : SpeechToText {
        var result = CompletableDeferred<String?>()
        var stopRequested = false
        override fun start() {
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
        override fun insert(field: FieldRef, text: String): InsertReceipt? {
            inserted += text
            return InsertReceipt(field, before = "", after = text, start = 0)
        }

        override fun undo(receipt: InsertReceipt) = true
    }

    private class FakeClipboard : ClipboardGateway {
        val copied = mutableListOf<String>()
        override fun copy(text: String) {
            copied += text
        }
    }

    private val field = FieldRef("a")

    @Test
    fun theTranscriptGoesIntoTheFocusedField() = runTest {
        val speech = FakeSpeech()
        val fields = FakeFields(field)
        val clipboard = FakeClipboard()
        val session = DictationSession(speech, fields, clipboard, backgroundScope)

        session.onTap()
        assertEquals(DictationPhase.Listening, session.state.value.phase)
        session.onTap()
        assertTrue(speech.stopRequested)
        speech.result.complete("open Spotify")
        advanceUntilIdle()

        assertEquals(listOf("open Spotify"), fields.inserted)
        assertEquals(emptyList(), clipboard.copied)
        assertEquals(DictationPhase.Idle, session.state.value.phase)
    }

    @Test
    fun aFieldThatLostTheFocusGetsNothingAndTheTextIsCopied() = runTest {
        val speech = FakeSpeech()
        val fields = FakeFields(field)
        val clipboard = FakeClipboard()
        val session = DictationSession(speech, fields, clipboard, backgroundScope)

        session.onTap()
        fields.focused = FieldRef("b")
        speech.result.complete("hello")
        advanceUntilIdle()

        assertEquals(emptyList(), fields.inserted)
        assertEquals(listOf("hello"), clipboard.copied)
    }

    @Test
    fun noFieldAtTheStartMeansTheClipboard() = runTest {
        val speech = FakeSpeech()
        val fields = FakeFields(null)
        val clipboard = FakeClipboard()
        val session = DictationSession(speech, fields, clipboard, backgroundScope)

        session.onTap()
        fields.focused = field
        speech.result.complete("hello")
        advanceUntilIdle()

        assertEquals(listOf("hello"), clipboard.copied)
    }

    @Test
    fun cancellingInsertsNothing() = runTest {
        val speech = FakeSpeech()
        val fields = FakeFields(field)
        val session = DictationSession(speech, fields, FakeClipboard(), backgroundScope)

        session.onTap()
        session.cancel()
        advanceUntilIdle()

        assertEquals(emptyList(), fields.inserted)
        assertEquals(DictationPhase.Idle, session.state.value.phase)
    }
}
