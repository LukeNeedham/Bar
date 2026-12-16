package com.lukeneedham.bar.voice.platform

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.os.SystemClock
import com.lukeneedham.bar.voice.bike.MessageRecorder
import com.lukeneedham.bar.voice.bike.RecordedMessage
import com.lukeneedham.common.logger.Logger
import java.io.File

/** Records an .m4a voice message in the app's private storage, from the headset microphone. */
class AndroidMessageRecorder(private val context: Context) : MessageRecorder {

    private var recorder: MediaRecorder? = null
    private var file: File? = null
    private var startedAt = 0L

    override fun start(): Boolean {
        cancel()
        val directory = File(context.filesDir, "voice").apply { mkdirs() }
        // Old messages that were neither sent nor kept are not kept
        directory.listFiles()?.forEach { it.delete() }
        val target = File(directory, "message-${System.currentTimeMillis()}.m4a")
        val created = createRecorder()
        return try {
            created.setAudioSource(MediaRecorder.AudioSource.MIC)
            created.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            created.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            created.setAudioChannels(1)
            created.setAudioSamplingRate(44_100)
            created.setAudioEncodingBitRate(64_000)
            created.setOutputFile(target.absolutePath)
            created.prepare()
            created.start()
            recorder = created
            file = target
            startedAt = SystemClock.elapsedRealtime()
            true
        } catch (e: Exception) {
            Logger.e("Could not record the voice message", e, tag = "BikeMode")
            created.release()
            target.delete()
            false
        }
    }

    override fun stop(): RecordedMessage? {
        val active = recorder ?: return null
        val target = file ?: return null
        recorder = null
        file = null
        val duration = SystemClock.elapsedRealtime() - startedAt
        return try {
            active.stop()
            RecordedMessage(path = target.absolutePath, durationMs = duration)
        } catch (e: RuntimeException) {
            // MediaRecorder throws when nothing was recorded
            Logger.w("The voice message was empty", e, tag = "BikeMode")
            target.delete()
            null
        } finally {
            active.release()
        }
    }

    override fun cancel() {
        val active = recorder ?: return
        recorder = null
        try {
            active.stop()
        } catch (e: RuntimeException) {
            Logger.w("The recording stopped before it had content", e, tag = "BikeMode")
        }
        active.release()
        file?.delete()
        file = null
    }

    override fun discard(message: RecordedMessage) {
        File(message.path).delete()
    }

    override fun keep(message: RecordedMessage): RecordedMessage {
        val directory = File(context.filesDir, "messages").apply { mkdirs() }
        val source = File(message.path)
        val target = File(directory, source.name)
        if (!source.renameTo(target)) {
            Logger.w("Could not keep the voice message", tag = "Voice")
            return message
        }
        return message.copy(path = target.absolutePath)
    }

    @Suppress("DEPRECATION")
    private fun createRecorder(): MediaRecorder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else MediaRecorder()
}
