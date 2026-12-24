package com.lukeneedham.bar.voice.platform

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.lukeneedham.bar.voice.whisper.ReportingSpeechToText
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CompletableDeferred

/**
 * Speech recognition on the device when the phone offers it. Only used on the main thread.
 *
 * The recognizer ends a recording by itself after a pause in speech, but the rider ends it with the button: whenever it stops on its own, it
 * is started again and the pieces are joined. Only [stopListening] (or [maxListenMs] with no press, unless [endsOnTimeout] is off) ends it.
 */
class AndroidSpeechToText(
    private val context: Context,
    private val cue: ListeningCue,
    /** Whether the listening cue sounds when the recognizer is ready: Dictate is silent, so it is made without. */
    private val playsCue: Boolean = true,
    /** Whether a recording ends by itself after [maxListenMs]. Dictate never does: only [stopListening] ends it. */
    private val endsOnTimeout: Boolean = true,
    /** Only the recognizer that runs on the phone: with none, a listening fails instead of using one that may send the audio away. */
    private val onDeviceOnly: Boolean = false,
) : ReportingSpeechToText {

    override var lastFailure: String? = null
        private set

    private var recognizer: SpeechRecognizer? = null
    private var result = CompletableDeferred<String?>()
    private var partial: String? = null
    private var peakLevel = Float.NEGATIVE_INFINITY
    private val handler = Handler(Looper.getMainLooper())
    private val segments = mutableListOf<String>()
    private var stopRequested = false
    private var cued = false
    private var segmentStartedAt = 0L
    private var quickFailures = 0
    private var hints: List<String> = emptyList()
    private val timeout = Runnable {
        Logger.i("Listening ended after $maxListenMs ms without a press", tag = "BikeMode")
        stopListening()
    }

    override fun start(hints: List<String>) {
        cancel()
        result = CompletableDeferred()
        partial = null
        peakLevel = Float.NEGATIVE_INFINITY
        segments.clear()
        stopRequested = false
        cued = false
        quickFailures = 0
        lastFailure = null
        this.hints = hints
        logInputDevices()
        val created = createRecognizer()
        if (created == null) {
            Logger.w("No speech recognizer on this phone", tag = "BikeMode")
            lastFailure = if (onDeviceOnly) "This phone has no on-device speech recognizer" else "No speech recognizer on this phone"
            result.complete(null)
            return
        }
        recognizer = created
        created.setRecognitionListener(listener)
        startSegment(created)
        if (endsOnTimeout) handler.postDelayed(timeout, maxListenMs)
    }

    override suspend fun awaitResult(): String? = result.await()

    override fun stopListening() {
        stopRequested = true
        recognizer?.stopListening()
    }

    override fun cancel() {
        recognizer?.cancel()
        finish(null)
    }

    private fun startSegment(target: SpeechRecognizer) {
        partial = null
        segmentStartedAt = SystemClock.elapsedRealtime()
        target.startListening(recognizerIntent())
    }

    /** One run of the recognizer is over: end the recording if the rider asked, or listen on. */
    private fun segmentEnded(error: Int?) {
        val active = recognizer ?: return
        partial?.takeIf { it.isNotBlank() }?.let { segments += it }
        val text = segments.joinToString(" ").ifBlank { null }
        val recoverable = error == null || error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT
        quickFailures = if (SystemClock.elapsedRealtime() - segmentStartedAt < quickMs) quickFailures + 1 else 0
        if (stopRequested || !recoverable || quickFailures >= maxQuickFailures) {
            if (text == null && error != null && !recoverable) lastFailure = "Recognizer error ${errorName(error)}"
            finish(text)
            return
        }
        // Not straight away: the recognizer answers "busy" while it is still handing over its result
        handler.post {
            if (recognizer === active) {
                try {
                    startSegment(active)
                } catch (e: RuntimeException) {
                    Logger.e("Could not keep listening", e, tag = "BikeMode")
                    finish(segments.joinToString(" ").ifBlank { null })
                }
            }
        }
    }

    private fun finish(text: String?) {
        handler.removeCallbacks(timeout)
        recognizer?.destroy()
        recognizer = null
        result.complete(text)
    }

    private fun createRecognizer(): SpeechRecognizer? = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && SpeechRecognizer.isOnDeviceRecognitionAvailable(context) ->
            SpeechRecognizer.createOnDeviceSpeechRecognizer(context)

        onDeviceOnly -> null
        SpeechRecognizer.isRecognitionAvailable(context) -> SpeechRecognizer.createSpeechRecognizer(context)
        else -> null
    }

    private fun errorName(error: Int): String = when (error) {
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "NETWORK_TIMEOUT"
        SpeechRecognizer.ERROR_NETWORK -> "NETWORK"
        SpeechRecognizer.ERROR_AUDIO -> "AUDIO"
        SpeechRecognizer.ERROR_SERVER -> "SERVER"
        SpeechRecognizer.ERROR_CLIENT -> "CLIENT"
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "RECOGNIZER_BUSY"
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "INSUFFICIENT_PERMISSIONS"
        else -> "$error"
    }

    private fun recognizerIntent() = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
        // Hints: the rider ends the recording with the button, so the recognizer should wait
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, silenceMs)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, silenceMs)
        // Words to expect: only Android 13 and later have the extra, and it is up to the recognizer whether it uses it
        if (hints.isNotEmpty() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            putStringArrayListExtra(RecognizerIntent.EXTRA_BIASING_STRINGS, ArrayList(hints))
        }
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            Logger.d("Ready for speech", tag = "BikeMode")
            if (!cued && playsCue) cue.ready()
            cued = true
        }

        override fun onBeginningOfSpeech() = Logger.d("Speech began", tag = "BikeMode")
        override fun onRmsChanged(rmsdB: Float) {
            peakLevel = maxOf(peakLevel, rmsdB)
        }

        override fun onBufferReceived(buffer: ByteArray?) = Unit
        override fun onEndOfSpeech() = Logger.d("Speech ended", tag = "BikeMode")
        override fun onEvent(eventType: Int, params: Bundle?) = Unit

        override fun onPartialResults(partialResults: Bundle?) {
            partial = partialResults?.firstTranscript() ?: partial
        }

        override fun onResults(results: Bundle?) {
            val text = results?.firstTranscript()
            if (!text.isNullOrBlank()) partial = text
            segmentEnded(error = null)
        }

        override fun onError(error: Int) {
            Logger.w("Speech recognition error $error (peak level $peakLevel dB, partial: $partial)", tag = "BikeMode")
            segmentEnded(error)
        }
    }

    /** Which microphones the phone offers, to see whether the headset one is there. */
    private fun logInputDevices() {
        val audioManager = context.getSystemService(AudioManager::class.java)
        val inputs = audioManager.getDevices(AudioManager.GET_DEVICES_INPUTS).joinToString { "type ${it.type} ${it.productName}" }
        Logger.d("Microphones: $inputs", tag = "BikeMode")
    }

    private fun Bundle.firstTranscript(): String? =
        getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()

    private companion object {
        const val silenceMs = 30_000L
        const val maxListenMs = 30_000L
        const val quickMs = 300L
        const val maxQuickFailures = 5
    }
}
