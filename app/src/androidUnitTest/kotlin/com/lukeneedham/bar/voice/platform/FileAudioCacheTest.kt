package com.lukeneedham.bar.voice.platform

import com.lukeneedham.bar.voice.tts.SpeechAudioFormat
import com.lukeneedham.bar.voice.tts.SynthesisResult
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class FileAudioCacheTest {
    private val dir = Files.createTempDirectory("voice-clips").toFile()

    private fun clip(size: Int, fill: Byte = 7) = SynthesisResult.Audio(ByteArray(size) { fill }, SpeechAudioFormat.Mp3)

    @Test
    fun aClipComesBackAsItWasKept() = runTest {
        val cache = FileAudioCache(dir, maxBytes = 1000)
        assertNull(cache.get("a"))
        cache.put("a", clip(10, 3))
        val back = cache.get("a")!!
        assertEquals(SpeechAudioFormat.Mp3, back.format)
        assertEquals(List(10) { 3.toByte() }, back.bytes.toList())
        assertNull(cache.get("b"))
    }

    @Test
    fun keepingAKeyAgainReplacesTheClip() = runTest {
        val cache = FileAudioCache(dir, maxBytes = 1000)
        cache.put("a", clip(10, 1))
        cache.put("a", clip(5, 2))
        assertEquals(List(5) { 2.toByte() }, cache.get("a")!!.bytes.toList())
        assertEquals(1, dir.listFiles()!!.size)
    }

    @Test
    fun theClipUsedLeastRecentlyGoesFirstWhenThereIsNoRoom() = runTest {
        val cache = FileAudioCache(dir, maxBytes = 25)
        cache.put("a", clip(10))
        cache.put("b", clip(10))
        cache.fileOf("a")!!.setLastModified(1_000_000)
        cache.fileOf("b")!!.setLastModified(2_000_000)
        cache.put("c", clip(10))
        assertNull(cache.get("a"))
        assertNotNull(cache.get("b"))
        assertNotNull(cache.get("c"))
    }
}
