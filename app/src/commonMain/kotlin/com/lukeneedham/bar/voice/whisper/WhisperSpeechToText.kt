package com.lukeneedham.bar.voice.whisper

import com.lukeneedham.bar.voice.bike.SettingsRepository
import com.lukeneedham.bar.voice.bike.SpeechToText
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
 * Records the microphone and sends the audio to the Whisper endpoint when the recording ends: the text comes back at the end, not
 * while speaking. It steps the parts in order: the engine is chosen when a recording starts (see [SpeechEngineChooser]) from the active speech model; with the phone's
 * recognizer as that model, no key or no network the [phone] recognizer does the whole recording instead, so that Bike Mode still works with no signal.
 *
 * The audio of a call that failed is kept ([retryLast]) until a call succeeds. Everything runs on the main thread: [scope] must be a main scope.
 */
class WhisperSpeechToText(
    private val use: SpeechUse,
    private val recorder: AudioRecorder,
    private val client: WhisperClient,
    private val settings: SettingsRepository,
    private val models: ModelRepository,
    private val network: NetworkStatus,
    private val phone: SpeechToText,
    private val scope: CoroutineScope,
    /** Sounds when the microphone is open: Bike Mode only. */
    private val cue: RecordingCue? = null,
) : SpeechToText {

    private var result = CompletableDeferred<String?>()
    private var setup: Job? = null
    private var call: Job? = null
    private var isRecording = false
    private var usesPhone = false
    private var endpoint: WhisperEndpoint? = null
    private var hints: List<String> = emptyList()
    private var unsent: ByteArray? = null

    override fun start(hints: List<String>) {
        cancel()
        val mine = CompletableDeferred<String?>()
        result = mine
        this.hints = hints
        setup = scope.launch {
            val saved = settings.load()
            val state = models.load()
            val target = ModelResolver.speechTarget(state, ModelResolver.speechIdOf(state, use), saved.whisperLanguage)
            val engine = SpeechEngineChooser.choose(
                preferred = if (target.isOnDevice) SpeechEngine.Phone else SpeechEngine.Whisper,
                hasKey = target.isReady,
                isOnline = network.isOnline(),
            )
            usesPhone = engine == SpeechEngine.Phone
            if (usesPhone) {
                phone.start(hints)
                launch { mine.complete(phone.awaitResult()) }
                return@launch
            }
            endpoint = target.endpoint
            try {
                recorder.start(saved.micSource)
                isRecording = true
                cue?.ready()
            } catch (e: Exception) {
                Logger.e("Could not open the microphone", e, tag = "Whisper")
                mine.complete(null)
            }
        }
    }

    override suspend fun awaitResult(): String? = result.await()

    override fun stopListening() {
        val mine = result
        scope.launch {
            setup?.join()
            if (result !== mine) return@launch
            if (usesPhone) phone.stopListening() else send(mine)
        }
    }

    override fun cancel() {
        setup?.cancel()
        call?.cancel()
        if (usesPhone) phone.cancel()
        if (isRecording) recorder.cancel()
        isRecording = false
        usesPhone = false
        result.complete(null)
    }

    /** Sends the audio that a failed call kept once more. Null when there is none, or it failed again. */
    suspend fun retryLast(): String? {
        val audio = unsent ?: return null
        val chosen = endpoint ?: return null
        return when (val outcome = client.transcribe(audio, chosen, hints, WhisperConfig.timeoutMs(use))) {
            is TranscribeResult.Text -> outcome.text.also { unsent = null }
            TranscribeResult.Empty -> null.also { unsent = null }
            is TranscribeResult.Failed -> null
        }
    }

    private fun send(mine: CompletableDeferred<String?>) {
        if (!isRecording) return
        isRecording = false
        val pcm = recorder.stop()
        val chosen = endpoint
        if (pcm == null || pcm.isEmpty() || chosen == null) {
            mine.complete(null)
            return
        }
        call = scope.launch {
            val wav = withContext(Dispatchers.Default) { WavEncoder.encode(VolumeNormalizer.normalize(pcm), WhisperConfig.sampleRate) }
            unsent = wav
            when (val outcome = client.transcribe(wav, chosen, hints, WhisperConfig.timeoutMs(use))) {
                is TranscribeResult.Text -> {
                    unsent = null
                    mine.complete(outcome.text)
                }
                TranscribeResult.Empty -> {
                    unsent = null
                    mine.complete(null)
                }
                is TranscribeResult.Failed -> mine.complete(null)
            }
        }
    }
}
