package com.lukeneedham.bar.voice.whisper

import com.lukeneedham.bar.voice.FakeModels
import com.lukeneedham.bar.voice.bike.BikeSettings
import com.lukeneedham.bar.voice.bike.SettingsRepository
import com.lukeneedham.bar.voice.models.ModelAccount
import com.lukeneedham.bar.voice.models.ModelEntry
import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.models.ModelResolver
import com.lukeneedham.bar.voice.models.ModelsState
import com.lukeneedham.bar.voice.models.ProviderKind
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

    /** A Groq account with a key and one with none (an OpenAI one), each with a speech model. */
    private val state = ModelsState(
        accounts = listOf(
            ModelAccount("groq", "Groq", ProviderKind.Groq, apiKey = "key"),
            ModelAccount("openai", "OpenAI", ProviderKind.OpenAi),
        ),
        models = listOf(
            ModelEntry("groq-speech", "Groq speech", ModelJob.SpeechToText, "groq"),
            ModelEntry("openai-speech", "OpenAI speech", ModelJob.SpeechToText, "openai"),
        ),
    ).normalized()

    private fun choice(id: String) = ModelResolver.speechChoices(state).first { it.modelId == id }

    private val onDeviceChoice = ModelResolver.speechChoices(state).first { it.isOnDevice }

    @Test
    fun aMissingKeyIsAnErrorAndNeverFallsBackToTheOtherService() = runTest {
        val recorder = FakeRecorder()
        val onDevice = FakeOnDevice()
        val speech = ExplicitSpeechToText(recorder, FakeTranscriber(TranscribeResult.Empty), FakeSettings(BikeSettings()), FakeModels(state), onDevice, backgroundScope)
        speech.start(choice("openai-speech"))
        advanceUntilIdle()
        val result = speech.awaitResult()
        assertIs<ExplicitSpeechResult.Error>(result)
        assertTrue("OpenAI" in result.reason)
        assertFalse(recorder.started)
        assertFalse(onDevice.started)
    }

    @Test
    fun theChosenModelIsTheOneThatIsCalled() = runTest {
        val transcriber = FakeTranscriber(TranscribeResult.Text("play daft punk"))
        val speech = ExplicitSpeechToText(FakeRecorder(), transcriber, FakeSettings(BikeSettings()), FakeModels(state), FakeOnDevice(), backgroundScope)
        speech.start(choice("groq-speech"))
        advanceUntilIdle()
        speech.stopListening()
        advanceUntilIdle()
        assertEquals(ExplicitSpeechResult.Text("play daft punk"), speech.awaitResult())
        assertEquals(listOf(WhisperProvider.Groq.defaultBaseUrl), transcriber.endpoints.map { it.baseUrl })
        assertEquals(listOf(WhisperProvider.Groq.defaultModel), transcriber.endpoints.map { it.model })
    }

    @Test
    fun theHintsAreSentToTheChosenModel() = runTest {
        val transcriber = FakeTranscriber(TranscribeResult.Text("hey genie what time is it"))
        val speech = ExplicitSpeechToText(FakeRecorder(), transcriber, FakeSettings(BikeSettings()), FakeModels(state), FakeOnDevice(), backgroundScope)
        speech.start(choice("groq-speech"), listOf("Genie", "Spotify"))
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
        val speech = ExplicitSpeechToText(FakeRecorder(), transcriber, FakeSettings(BikeSettings()), FakeModels(state), onDevice, backgroundScope)
        speech.start(choice("groq-speech"))
        advanceUntilIdle()
        speech.stopListening()
        advanceUntilIdle()
        assertEquals(ExplicitSpeechResult.Error("UnknownHostException: api.groq.com"), speech.awaitResult())
        assertFalse(onDevice.started)
    }

    @Test
    fun aModelThatWasDeletedIsAnErrorAndNotAFallback() = runTest {
        val onDevice = FakeOnDevice(text = "should not be used")
        val speech = ExplicitSpeechToText(FakeRecorder(), FakeTranscriber(TranscribeResult.Empty), FakeSettings(BikeSettings()), FakeModels(state), onDevice, backgroundScope)
        speech.start(choice("groq-speech").copy(modelId = "gone"))
        advanceUntilIdle()
        assertIs<ExplicitSpeechResult.Error>(speech.awaitResult())
        assertFalse(onDevice.started)
    }

    @Test
    fun onDeviceUsesOnlyThePhoneAndNeverTheNetwork() = runTest {
        val transcriber = FakeTranscriber(TranscribeResult.Text("cloud"))
        val onDevice = FakeOnDevice(text = "pause the music")
        val speech = ExplicitSpeechToText(FakeRecorder(), transcriber, FakeSettings(BikeSettings()), FakeModels(state), onDevice, backgroundScope)
        speech.start(onDeviceChoice)
        advanceUntilIdle()
        speech.stopListening()
        advanceUntilIdle()
        assertEquals(ExplicitSpeechResult.Text("pause the music"), speech.awaitResult())
        assertTrue(transcriber.endpoints.isEmpty())
    }

    @Test
    fun onDeviceReportsWhyItCouldNotRun() = runTest {
        val onDevice = FakeOnDevice(text = null, lastFailure = "This phone has no on-device speech recognizer")
        val speech = ExplicitSpeechToText(FakeRecorder(), FakeTranscriber(TranscribeResult.Empty), FakeSettings(BikeSettings()), FakeModels(state), onDevice, backgroundScope)
        speech.start(onDeviceChoice)
        advanceUntilIdle()
        speech.stopListening()
        advanceUntilIdle()
        assertEquals(ExplicitSpeechResult.Error("This phone has no on-device speech recognizer"), speech.awaitResult())
    }

    @Test
    fun heardNothingIsNotAnError() = runTest {
        val onDevice = FakeOnDevice(text = null)
        val speech = ExplicitSpeechToText(FakeRecorder(), FakeTranscriber(TranscribeResult.Empty), FakeSettings(BikeSettings()), FakeModels(state), onDevice, backgroundScope)
        speech.start(onDeviceChoice)
        advanceUntilIdle()
        speech.stopListening()
        advanceUntilIdle()
        assertEquals(ExplicitSpeechResult.NothingHeard, speech.awaitResult())
    }
}
