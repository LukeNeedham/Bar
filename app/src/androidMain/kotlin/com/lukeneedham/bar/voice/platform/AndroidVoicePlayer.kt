package com.lukeneedham.bar.voice.platform

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.lukeneedham.bar.voice.bike.VoicePlayer
import com.lukeneedham.common.logger.Logger
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

class AndroidVoicePlayer : VoicePlayer {

    private var player: MediaPlayer? = null

    override suspend fun play(filePath: String) {
        suspendCancellableCoroutine<Unit> { continuation ->
            val created = MediaPlayer()
            player = created
            val finished: () -> Unit = {
                release(created)
                if (continuation.isActive) continuation.resume(Unit)
            }
            continuation.invokeOnCancellation { release(created) }
            try {
                created.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANT)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build(),
                )
                created.setDataSource(filePath)
                created.setOnPreparedListener { it.start() }
                created.setOnCompletionListener { finished() }
                created.setOnErrorListener { _, _, _ ->
                    finished()
                    true
                }
                created.prepareAsync()
            } catch (e: Exception) {
                Logger.e("Could not play the voice message", e, tag = "BikeMode")
                finished()
            }
        }
    }

    override fun stop() {
        player?.let { release(it) }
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
