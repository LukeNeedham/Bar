package com.lukeneedham.bar.voice.whisper

/**
 * Makes quiet speech (a whisper) louder before it is sent. Only boosts: audio that is loud enough, or so quiet that it is only noise, is
 * left alone, and the gain is capped so that the noise of a mostly silent recording is not blown up.
 */
object VolumeNormalizer {
    /** The level, out of 32767, that the loud part of the speech is brought to. */
    private const val target = 26_000

    /** At or above this level the recording is loud enough already. */
    private const val loudEnough = 16_000

    /** Below this level there is only noise, which boosting would make worse. */
    private const val noiseFloor = 150

    private const val maxGain = 30.0

    /** Loudness is measured at this share of the loudest samples, so that one click does not decide it. */
    private const val topShare = 0.001

    private const val bucketSize = 128
    private const val bucketCount = 32_768 / bucketSize + 1

    /** [pcm] is mono 16-bit little-endian; the result has the same length. */
    fun normalize(pcm: ByteArray): ByteArray {
        val count = pcm.size / 2
        if (count == 0) return pcm
        val level = loudLevel(pcm, count)
        if (level < noiseFloor || level >= loudEnough) return pcm
        val gain = minOf(target.toDouble() / level, maxGain)
        val out = pcm.copyOf()
        for (i in 0 until count) {
            val scaled = (sample(pcm, i) * gain).toInt().coerceIn(-32768, 32767)
            out[2 * i] = scaled.toByte()
            out[2 * i + 1] = (scaled shr 8).toByte()
        }
        return out
    }

    /** The level that [topShare] of the samples are louder than, to the bucket. */
    private fun loudLevel(pcm: ByteArray, count: Int): Int {
        val buckets = IntArray(bucketCount)
        for (i in 0 until count) buckets[kotlin.math.abs(sample(pcm, i)) / bucketSize]++
        val skip = (count * topShare).toInt()
        var passed = 0
        for (bucket in bucketCount - 1 downTo 0) {
            passed += buckets[bucket]
            if (passed > skip) return minOf((bucket + 1) * bucketSize, 32_767)
        }
        return 0
    }

    private fun sample(pcm: ByteArray, index: Int): Int =
        ((pcm[2 * index + 1].toInt() shl 8) or (pcm[2 * index].toInt() and 0xFF))
}
