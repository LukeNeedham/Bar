package com.lukeneedham.bar.voice.whisper

import com.lukeneedham.bar.voice.bike.SettingsRepository
import com.lukeneedham.bar.voice.models.ModelRepository
import com.lukeneedham.bar.voice.models.ModelResolver
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Listens with exactly the engine that was asked for, and never with another: with no key, no network, an error answer or no on-device
 * recognizer, the result is an [ExplicitSpeechResult.Error] that says why. Used by the voice test page, to know what handled the speech.
 * Everything runs on the main thread: [scope] must be a main scope.
 */
class ExplicitSpeechToText(
    private val recorder: AudioRecorder,
    private val client: Transcriber,
    private val settings: SettingsRepository,
    private val models: ModelRepository,
    private val onDevice: ReportingSpeechToText,
    private val scope: CoroutineScope,
) {
    private var result = CompletableDeferred<ExplicitSpeechResult>()
    private var setup: Job? = null
    private var call: Job? = null
    private var isOnDeviceChoice = true
    private var endpoint: WhisperEndpoint? = null
    private var isRecording = false
    private var hints: List<String> = emptyList()

    fun start(chosen: SpeechChoice, hints: List<String> = emptyList()) {
        cancel()
        val mine = CompletableDeferred<ExplicitSpeechResult>()
        result = mine
        isOnDeviceChoice = chosen.isOnDevice
        this.hints = hints
        setup = scope.launch {
            if (chosen.isOnDevice) {
                startOnDevice(mine, hints)
                return@launch
            }
            val saved = settings.load()
            val target = ModelResolver.speechTarget(models.load(), chosen.modelId, saved.whisperLanguage)
            val found = target.endpoint
            if (found == null) {
                mine.complete(ExplicitSpeechResult.Error("The model ${chosen.name} no longer exists. Pick another."))
                return@launch
            }
            if (!target.isReady) {
                mine.complete(ExplicitSpeechResult.Error("No API key or address is saved for ${target.accountName}. Add it in the model settings."))
                return@launch
            }
            endpoint = found
            try {
                recorder.start(saved.micSource)
                isRecording = true
            } catch (e: Exception) {
                Logger.e("Could not open the microphone", e, tag = "Whisper")
                mine.complete(ExplicitSpeechResult.Error("Could not open the microphone: ${e.message}"))
            }
        }
    }

    private fun startOnDevice(mine: CompletableDeferred<ExplicitSpeechResult>, hints: List<String>) {
        onDevice.start(hints)
        scope.launch {
            val text = onDevice.awaitResult()
            val failure = onDevice.lastFailure
            mine.complete(
                when {
                    !text.isNullOrBlank() -> ExplicitSpeechResult.Text(text)
                    failure != null -> ExplicitSpeechResult.Error(failure)
                    else -> ExplicitSpeechResult.NothingHeard
                },
            )
        }
    }

    suspend fun awaitResult(): ExplicitSpeechResult = result.await()

    /** Ends the listening: the audio is sent now (or the on-device recognizer is told to finish). */
    fun stopListening() {
        val mine = result
        scope.launch {
            setup?.join()
            if (result !== mine) return@launch
            if (isOnDeviceChoice) onDevice.stopListening() else send(mine)
        }
    }

    fun cancel() {
        setup?.cancel()
        call?.cancel()
        onDevice.cancel()
        if (isRecording) recorder.cancel()
        isRecording = false
        result.complete(ExplicitSpeechResult.NothingHeard)
    }

    private fun send(mine: CompletableDeferred<ExplicitSpeechResult>) {
        if (!isRecording) return
        isRecording = false
        val pcm = recorder.stop()
        val chosen = endpoint
        if (pcm == null || pcm.isEmpty() || chosen == null) {
            mine.complete(ExplicitSpeechResult.NothingHeard)
            return
        }
        call = scope.launch {
            val wav = withContext(Dispatchers.Default) { WavEncoder.encode(VolumeNormalizer.normalize(pcm), WhisperConfig.sampleRate) }
            val outcome = client.transcribe(wav, chosen, hints, WhisperConfig.timeoutMs(SpeechUse.Command))
            mine.complete(
                when (outcome) {
                    is TranscribeResult.Text -> ExplicitSpeechResult.Text(outcome.text)
                    TranscribeResult.Empty -> ExplicitSpeechResult.NothingHeard
                    is TranscribeResult.Failed -> ExplicitSpeechResult.Error(outcome.reason)
                },
            )
        }
    }
}
