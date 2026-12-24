package com.lukeneedham.bar.voice.whisper

import com.lukeneedham.bar.voice.bike.BikeSettings
import com.lukeneedham.bar.voice.bike.SettingsRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ExplicitSpeechToTextTest {

    private class FakeSettings(var value: BikeSettings) : SettingsRepository {
        override suspend fun load() = value
        override suspend fun save(settings: BikeSettings) {
            value = settings
        }
    }

    private class FakeRecorder : AudioRecorder {
        var started = false
        override fun start(source: MicSource) {
            started = true
        }

        override fun stop(): ByteArray? = ByteArray(3200)
        override fun cancel() = Unit
    }

    private class FakeTranscriber(var answer: TranscribeResult) : Transcriber {
        var endpoints = mutableListOf<WhisperEndpoint>()
        var hintsSent = mutableListOf<List<String>>()
        override suspend fun transcribe(wav: ByteArray, endpoint: WhisperEndpoint, hints: List<String>, timeoutMs: Long): TranscribeResult {
            endpoints += endpoint
            hintsSent += hints
            return answer
        }
    }

    private class FakeOnDevice(var text: String? = null, override var lastFailure: String? = null) : ReportingSpeechToText {
        var started = false
        private var result = CompletableDeferred<String?>()
        override fun start(hints: List<String>) {
            started = true
            result = CompletableDeferred()
        }

        override suspend fun awaitResult(): String? = result.await()
        override fun stopListening() {
            result.complete(text)
        }

        override fun cancel() {
            result.complete(null)
        }
    }

    private val key = WhisperProfile(apiKey = "key")

    @Test
    fun aMissingKeyIsAnErrorAndNeverFallsBackToTheOtherService() = runTest {
        // Only Groq has a key; OpenAI is the one chosen
        val recorder = FakeRecorder()
        val onDevice = FakeOnDevice()
        val speech = ExplicitSpeechToText(recorder, FakeTranscriber(TranscribeResult.Empty), FakeSettings(BikeSettings(groqProfile = key)), onDevice, backgroundScope)
        speech.start(SpeechChoice.OpenAi)
        advanceUntilIdle()
        val result = speech.awaitResult()
        assertIs<ExplicitSpeechResult.Error>(result)
        assertTrue("OpenAi" in result.reason)
        assertFalse(recorder.started)
        assertFalse(onDevice.started)
    }

    @Test
    fun theChosenServiceIsTheOneThatIsCalled() = runTest {
        val transcriber = FakeTranscriber(TranscribeResult.Text("play daft punk"))
        val settings = BikeSettings(whisperProvider = WhisperProvider.OpenAi, groqProfile = key, openAiProfile = key)
        val speech = ExplicitSpeechToText(FakeRecorder(), transcriber, FakeSettings(settings), FakeOnDevice(), backgroundScope)
        speech.start(SpeechChoice.Groq)
        advanceUntilIdle()
        speech.stopListening()
        advanceUntilIdle()
        assertEquals(ExplicitSpeechResult.Text("play daft punk"), speech.awaitResult())
        assertEquals(listOf(WhisperProvider.Groq.defaultBaseUrl), transcriber.endpoints.map { it.baseUrl })
    }

    @Test
    fun theHintsAreSentToTheChosenService() = runTest {
        val transcriber = FakeTranscriber(TranscribeResult.Text("hey genie what time is it"))
        val speech = ExplicitSpeechToText(FakeRecorder(), transcriber, FakeSettings(BikeSettings(groqProfile = key)), FakeOnDevice(), backgroundScope)
        speech.start(SpeechChoice.Groq, listOf("Genie", "Spotify"))
        advanceUntilIdle()
        speech.stopListening()
        advanceUntilIdle()
        speech.awaitResult()
        assertEquals(listOf(listOf("Genie", "Spotify")), transcriber.hintsSent)
    }

    @Test
    fun aFailedCallShowsItsReasonInsteadOfUsingThePhone() = runTest {
        val onDevice = FakeOnDevice(text = "should not be used")
        val transcriber = FakeTranscriber(TranscribeResult.Failed("UnknownHostException: api.groq.com"))
        val speech = ExplicitSpeechToText(FakeRecorder(), transcriber, FakeSettings(BikeSettings(groqProfile = key)), onDevice, backgroundScope)
        speech.start(SpeechChoice.Groq)
        advanceUntilIdle()
        speech.stopListening()
        advanceUntilIdle()
        assertEquals(ExplicitSpeechResult.Error("UnknownHostException: api.groq.com"), speech.awaitResult())
        assertFalse(onDevice.started)
    }

    @Test
    fun onDeviceUsesOnlyThePhoneAndNeverTheNetwork() = runTest {
        val transcriber = FakeTranscriber(TranscribeResult.Text("cloud"))
        val onDevice = FakeOnDevice(text = "pause the music")
        val speech = ExplicitSpeechToText(FakeRecorder(), transcriber, FakeSettings(BikeSettings(groqProfile = key)), onDevice, backgroundScope)
        speech.start(SpeechChoice.OnDevice)
        advanceUntilIdle()
        speech.stopListening()
        advanceUntilIdle()
        assertEquals(ExplicitSpeechResult.Text("pause the music"), speech.awaitResult())
        assertTrue(transcriber.endpoints.isEmpty())
    }

    @Test
    fun onDeviceReportsWhyItCouldNotRun() = runTest {
        val onDevice = FakeOnDevice(text = null, lastFailure = "This phone has no on-device speech recognizer")
        val speech = ExplicitSpeechToText(FakeRecorder(), FakeTranscriber(TranscribeResult.Empty), FakeSettings(BikeSettings()), onDevice, backgroundScope)
        speech.start(SpeechChoice.OnDevice)
        advanceUntilIdle()
        speech.stopListening()
        advanceUntilIdle()
        assertEquals(ExplicitSpeechResult.Error("This phone has no on-device speech recognizer"), speech.awaitResult())
    }

    @Test
    fun heardNothingIsNotAnError() = runTest {
        val onDevice = FakeOnDevice(text = null)
        val speech = ExplicitSpeechToText(FakeRecorder(), FakeTranscriber(TranscribeResult.Empty), FakeSettings(BikeSettings()), onDevice, backgroundScope)
        speech.start(SpeechChoice.OnDevice)
        advanceUntilIdle()
        speech.stopListening()
        advanceUntilIdle()
        assertEquals(ExplicitSpeechResult.NothingHeard, speech.awaitResult())
    }
}
