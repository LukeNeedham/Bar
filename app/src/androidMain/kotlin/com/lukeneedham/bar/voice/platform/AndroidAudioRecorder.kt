package com.lukeneedham.bar.voice.platform

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import com.lukeneedham.bar.voice.whisper.AudioRecorder
import com.lukeneedham.bar.voice.whisper.MicSource
import com.lukeneedham.bar.voice.whisper.PcmBuffer
import com.lukeneedham.bar.voice.whisper.WhisperConfig
import com.lukeneedham.common.logger.Logger

/** Reads the microphone on a thread of its own into a [PcmBuffer], which stops growing at the length cap. */
class AndroidAudioRecorder : AudioRecorder {

    private var record: AudioRecord? = null
    private var thread: Thread? = null
    private var buffer: PcmBuffer? = null

    @Volatile
    private var isRunning = false

    @SuppressLint("MissingPermission")
    override fun start(source: MicSource) {
        cancel()
        val minSize = AudioRecord.getMinBufferSize(WhisperConfig.sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val target = AudioRecord(
            if (source == MicSource.Plain) MediaRecorder.AudioSource.MIC else MediaRecorder.AudioSource.VOICE_RECOGNITION,
            WhisperConfig.sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            maxOf(minSize, WhisperConfig.sampleRate * WhisperConfig.bytesPerSample),
        )
        if (target.state != AudioRecord.STATE_INITIALIZED) {
            target.release()
            error("The microphone could not be opened")
        }
        val pcm = PcmBuffer(WhisperConfig.maxPcmBytes)
        target.startRecording()
        record = target
        buffer = pcm
        isRunning = true
        thread = Thread {
            val chunk = ByteArray(chunkSize)
            while (isRunning) {
                val count = target.read(chunk, 0, chunk.size)
                if (count <= 0) continue
                if (pcm.append(chunk, count)) {
                    Logger.i("Recording reached its length cap", tag = "Whisper")
                    break
                }
            }
        }.also { it.start() }
    }

    override fun stop(): ByteArray? {
        val pcm = buffer ?: return null
        release()
        return pcm.toByteArray()
    }

    override fun cancel() {
        release()
    }

    private fun release() {
        isRunning = false
        try {
            thread?.join(joinMs)
            record?.stop()
        } catch (e: RuntimeException) {
            Logger.w("Could not stop the recording", e, tag = "Whisper")
        } finally {
            record?.release()
            record = null
            thread = null
            buffer = null
        }
    }

    private companion object {
        const val chunkSize = 4096
        const val joinMs = 500L
    }
}
