package com.lukeneedham.bar.voice.platform

import com.lukeneedham.bar.voice.tts.AudioCache
import com.lukeneedham.bar.voice.tts.SpeechAudioFormat
import com.lukeneedham.bar.voice.tts.SynthesisResult
import com.lukeneedham.common.logger.Logger
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * The clips as files of [dir], one for each key, named after the hash of the key. A clip that is read is touched, and when the files are more than
 * [maxBytes] the ones that were used least recently are deleted.
 */
class FileAudioCache(private val dir: File, private val maxBytes: Long) : AudioCache {

    private val lock = Mutex()

    override suspend fun get(key: String): SynthesisResult.Audio? = lock.withLock {
        withContext(Dispatchers.IO) {
            try {
                val file = fileOf(key) ?: return@withContext null
                val format = SpeechAudioFormat.entries.firstOrNull { it.extension == file.extension } ?: return@withContext null
                val bytes = file.readBytes()
                if (bytes.isEmpty()) return@withContext null
                file.setLastModified(System.currentTimeMillis())
                SynthesisResult.Audio(bytes, format)
            } catch (e: IOException) {
                Logger.w("Could not read a cached voice clip", e, tag = "BikeMode")
                null
            }
        }
    }

    override suspend fun put(key: String, audio: SynthesisResult.Audio) {
        lock.withLock {
            withContext(Dispatchers.IO) {
                try {
                    dir.mkdirs()
                    val name = hashOf(key)
                    val temporary = File(dir, "$name.tmp")
                    temporary.writeBytes(audio.bytes)
                    fileOf(key)?.delete()
                    if (!temporary.renameTo(File(dir, "$name.${audio.format.extension}"))) temporary.delete()
                    evict()
                } catch (e: IOException) {
                    Logger.w("Could not keep a voice clip", e, tag = "BikeMode")
                }
            }
        }
    }

    /** The file of [key], if there is one. */
    internal fun fileOf(key: String): File? {
        val prefix = hashOf(key) + "."
        return dir.listFiles()?.firstOrNull { it.name.startsWith(prefix) && it.extension != "tmp" }
    }

    private fun evict() {
        val files = dir.listFiles()?.filter { it.extension != "tmp" }?.sortedBy { it.lastModified() }.orEmpty().toMutableList()
        var total = files.sumOf { it.length() }
        while (total > maxBytes && files.isNotEmpty()) {
            val oldest = files.removeAt(0)
            total -= oldest.length()
            oldest.delete()
        }
    }

    private fun hashOf(key: String): String =
        MessageDigest.getInstance("SHA-256").digest(key.encodeToByteArray()).joinToString("") { "%02x".format(it) }
}
