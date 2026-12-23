package com.lukeneedham.bar.voice.whisper

import kotlin.math.max

/** Puts the header of a WAV file in front of mono 16-bit PCM. */
object WavEncoder {
    private const val headerSize = 44

    fun encode(pcm: ByteArray, sampleRate: Int): ByteArray {
        val out = ByteArray(headerSize + pcm.size)
        val byteRate = sampleRate * 2
        "RIFF".encodeToByteArray().copyInto(out, 0)
        writeInt(out, 4, 36 + pcm.size)
        "WAVEfmt ".encodeToByteArray().copyInto(out, 8)
        writeInt(out, 16, 16)
        writeShort(out, 20, 1)
        writeShort(out, 22, 1)
        writeInt(out, 24, sampleRate)
        writeInt(out, 28, byteRate)
        writeShort(out, 32, 2)
        writeShort(out, 34, 16)
        "data".encodeToByteArray().copyInto(out, 36)
        writeInt(out, 40, pcm.size)
        pcm.copyInto(out, headerSize)
        return out
    }

    /** The length of a WAV made by [encode], in seconds. */
    fun durationSeconds(wav: ByteArray, sampleRate: Int): Double = max(0, wav.size - headerSize) / (sampleRate * 2.0)

    private fun writeInt(out: ByteArray, at: Int, value: Int) {
        for (i in 0 until 4) out[at + i] = (value shr (8 * i)).toByte()
    }

    private fun writeShort(out: ByteArray, at: Int, value: Int) {
        out[at] = value.toByte()
        out[at + 1] = (value shr 8).toByte()
    }
}
