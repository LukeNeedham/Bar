package com.lukeneedham.bar.voice.platform

import android.content.Context
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.lukeneedham.bar.voice.bike.Phrase
import com.lukeneedham.bar.voice.bike.Speaker
import com.lukeneedham.common.logger.Logger
import java.util.UUID
import kotlin.coroutines.resume
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.suspendCancellableCoroutine
import org.jetbrains.compose.resources.getString

/** Text to speech, which waits for the send sound to end. The engine starts on the first use and is kept. */
class AndroidSpeaker(private val context: Context, private val cue: ListeningCue) : Speaker {

    private var starting: CompletableDeferred<TextToSpeech?>? = null
    private var ready: TextToSpeech? = null

    override suspend fun say(phrase: Phrase, vararg args: Any) {
        speakText(getString(phrase.resource, *args))
    }

    override suspend fun speakText(text: String) {
        val engine = engine() ?: return
        // Never over the send sound
        cue.awaitIdle()
        suspendCancellableCoroutine<Unit> { continuation ->
            val id = UUID.randomUUID().toString()
            val finished: () -> Unit = {
                if (continuation.isActive) continuation.resume(Unit)
            }
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit
                override fun onDone(utteranceId: String?) = finished()

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) = finished()
                override fun onError(utteranceId: String?, errorCode: Int) = finished()
                override fun onStop(utteranceId: String?, interrupted: Boolean) = finished()
            })
            continuation.invokeOnCancellation { engine.stop() }
            if (engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, id) == TextToSpeech.ERROR) finished()
        }
    }

    override fun stop() {
        ready?.stop()
    }

    private suspend fun engine(): TextToSpeech? {
        val pending = starting ?: CompletableDeferred<TextToSpeech?>().also { deferred ->
            starting = deferred
            var created: TextToSpeech? = null
            created = TextToSpeech(context) { status ->
                val engine = created
                if (status == TextToSpeech.SUCCESS && engine != null) {
                    engine.setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANT)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build(),
                    )
                    ready = engine
                    deferred.complete(engine)
                } else {
                    Logger.e("Text to speech did not start: $status", tag = "BikeMode")
                    starting = null
                    deferred.complete(null)
                }
            }
        }
        return pending.await()
    }
}
