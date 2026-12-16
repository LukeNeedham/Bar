package com.lukeneedham.bar.voice.platform

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import com.lukeneedham.common.logger.Logger
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay

/** Short sounds and a buzz that tell the rider what is going on, since nothing on the black screen can. */
class ListeningCue(context: Context) {

    private val vibrator = context.getSystemService(Vibrator::class.java)

    private var startTrack: AudioTrack? = null
    private var endTrack: AudioTrack? = null
    private var busyUntil = 0L

    /** Recording starts: the microphone is ready. Two quick beeps. */
    fun ready() {
        val track = startTrack ?: buildTrack(beepSamples()).also { startTrack = it }
        playTrack(track)
    }

    /** Recording ends and the message is sent: a whoosh. */
    fun stopped() {
        val track = endTrack ?: buildTrack(whooshSamples()).also { endTrack = it }
        playTrack(track)
        busyUntil = SystemClock.elapsedRealtime() + whooshMs + tailMs
        buzz()
    }

    /** Returns once the send sound has finished, so that nothing is spoken over it. */
    suspend fun awaitIdle() {
        val remaining = busyUntil - SystemClock.elapsedRealtime()
        if (remaining > 0) delay(remaining)
    }

    /** Two short beeps with a small gap. */
    private fun beepSamples(): ShortArray {
        val beep = tone(beepHz, beepHz, beepMs)
        return beep + ShortArray(sampleRate * beepGapMs / 1000) + beep
    }

    /** Noise through a low-pass filter that opens and closes again, under a swelling and fading volume: air rushing past. */
    private fun whooshSamples(): ShortArray {
        val count = sampleRate * whooshMs / 1000
        val random = Random(1)
        var low = 0.0
        return ShortArray(count) { i ->
            val t = i.toDouble() / count
            val bump = sin(PI * t)
            val cutoff = 300 + 3500 * bump * bump
            val alpha = 1 - exp(-2 * PI * cutoff / sampleRate)
            low += alpha * ((random.nextDouble() * 2 - 1) - low)
            val envelope = bump * bump * minOf(1.0, i.toDouble() / (sampleRate * fadeMs / 1000))
            (low * envelope * Short.MAX_VALUE * whooshGain).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    /** A sine tone whose pitch glides from [fromHz] to [toHz], with short fades so it does not click. */
    private fun tone(fromHz: Int, toHz: Int, durationMs: Int): ShortArray {
        val count = sampleRate * durationMs / 1000
        val fade = sampleRate * fadeMs / 1000
        var phase = 0.0
        return ShortArray(count) { i ->
            val hz = fromHz + (toHz - fromHz) * i.toDouble() / count
            phase += 2 * PI * hz / sampleRate
            val envelope = minOf(1.0, i.toDouble() / fade, (count - i).toDouble() / fade)
            (sin(phase) * envelope * Short.MAX_VALUE * amplitude).toInt().toShort()
        }
    }

    private fun buildTrack(samples: ShortArray): AudioTrack? = try {
        AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
            .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(sampleRate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(samples.size * 2)
            .build()
            .also { it.write(samples, 0, samples.size) }
    } catch (e: RuntimeException) {
        Logger.w("Could not build the cue sound", e, tag = "BikeMode")
        null
    }

    private fun playTrack(track: AudioTrack?) {
        try {
            track ?: return
            track.stop()
            track.setPlaybackHeadPosition(0)
            track.play()
        } catch (e: RuntimeException) {
            Logger.w("Could not play the cue sound", e, tag = "BikeMode")
        }
    }

    /** The long press of the button was recognized when it starts a recording: a buzz only, the beeps follow when the microphone is ready. */
    fun held() {
        buzz()
    }

    @Suppress("DEPRECATION")
    private fun buzz() {
        try {
            if (vibrator == null || !vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(buzzMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                vibrator.vibrate(buzzMs)
            }
        } catch (e: RuntimeException) {
            Logger.w("Could not buzz", e, tag = "BikeMode")
        }
    }

    private companion object {
        const val sampleRate = 22_050
        const val beepHz = 1000
        const val beepMs = 70
        const val beepGapMs = 60
        const val whooshMs = 380
        const val tailMs = 60L
        const val whooshGain = 0.08
        const val fadeMs = 8
        const val amplitude = 0.7
        const val buzzMs = 80L
    }
}
