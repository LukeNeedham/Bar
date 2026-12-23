package com.lukeneedham.bar.voice.whisper

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class VolumeNormalizerTest {
    private fun pcm(vararg samples: Int): ByteArray {
        val out = ByteArray(samples.size * 2)
        samples.forEachIndexed { i, s ->
            out[2 * i] = s.toByte()
            out[2 * i + 1] = (s shr 8).toByte()
        }
        return out
    }

    private fun samples(pcm: ByteArray) = List(pcm.size / 2) { (pcm[2 * it + 1].toInt() shl 8) or (pcm[2 * it].toInt() and 0xFF) }

    private fun wave(peak: Int, count: Int = 2000) = pcm(*IntArray(count) { if (it % 2 == 0) peak else -peak })

    @Test
    fun quietSpeechIsBroughtUp() {
        val out = samples(VolumeNormalizer.normalize(wave(1000)))
        assertTrue(out.maxOf { abs(it) } in 24_000..27_000, "peak was ${out.maxOf { abs(it) }}")
        assertTrue(out[0] > 0 && out[1] < 0, "signs are kept")
    }

    @Test
    fun loudSpeechIsLeftAlone() {
        val loud = wave(20_000)
        assertContentEquals(loud, VolumeNormalizer.normalize(loud))
    }

    @Test
    fun noiseAndSilenceAreLeftAlone() {
        val silence = ByteArray(4000)
        assertContentEquals(silence, VolumeNormalizer.normalize(silence))
        val noise = wave(50)
        assertContentEquals(noise, VolumeNormalizer.normalize(noise))
    }

    @Test
    fun gainIsCapped() {
        val out = samples(VolumeNormalizer.normalize(wave(200)))
        assertEquals(30 * 200, out.maxOf { abs(it) }, "at most 30 times louder")
    }

    @Test
    fun oneClickDoesNotDecideTheLevel() {
        val data = IntArray(10_000) { if (it % 2 == 0) 1000 else -1000 }
        data[5000] = 30_000
        val out = samples(VolumeNormalizer.normalize(pcm(*data)))
        assertTrue(out[0] > 10_000, "the speech was boosted, not left at ${out[0]}")
        assertEquals(32_767, out[5000], "the click is clipped, not wrapped")
    }

    @Test
    fun emptyInputIsReturned() {
        assertEquals(0, VolumeNormalizer.normalize(ByteArray(0)).size)
    }
}
