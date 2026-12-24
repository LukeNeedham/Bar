package com.lukeneedham.bar.voice.platform

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.lukeneedham.bar.voice.tts.AudioClipPlayer
import com.lukeneedham.bar.voice.tts.SynthesisResult
import com.lukeneedham.common.logger.Logger
import java.io.File
import java.util.UUID
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

/** Plays the audio of a cloud voice with the media player, as speech for an assistant, after the send sound. */
class AndroidClipPlayer(private val context: Context, private val cue: ListeningCue) : AudioClipPlayer {

    private var player: MediaPlayer? = null

    override suspend fun play(audio: SynthesisResult.Audio): Boolean {
        val file = File(context.cacheDir, "voice-${UUID.randomUUID()}.${audio.format.extension}")
        try {
            withContext(Dispatchers.IO) { file.writeBytes(audio.bytes) }
            // Never over the send sound
            cue.awaitIdle()
            return withContext(Dispatchers.Main) { playFile(file) }
        } catch (e: java.io.IOException) {
            Logger.e("Could not write the voice clip", e, tag = "BikeMode")
            return false
        } finally {
            file.delete()
        }
    }

    override fun stop() {
        player?.let { release(it) }
    }

    private suspend fun playFile(file: File): Boolean = suspendCancellableCoroutine { continuation ->
        val created = MediaPlayer()
        player = created
        val finished: (Boolean) -> Unit = { played ->
            release(created)
            if (continuation.isActive) continuation.resume(played)
        }
        continuation.invokeOnCancellation { release(created) }
        try {
            created.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANT)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            created.setDataSource(file.path)
            created.setOnPreparedListener { it.start() }
            created.setOnCompletionListener { finished(true) }
            created.setOnErrorListener { _, what, extra ->
                Logger.w("The voice clip failed to play: $what $extra", tag = "BikeMode")
                finished(false)
                true
            }
            created.prepareAsync()
        } catch (e: Exception) {
            Logger.e("Could not play the voice clip", e, tag = "BikeMode")
            finished(false)
        }
    }

    private fun release(target: MediaPlayer) {
        try {
            target.release()
        } catch (e: IllegalStateException) {
            Logger.w("The player was already released", e, tag = "BikeMode")
        }
        if (player === target) player = null
    }
}
