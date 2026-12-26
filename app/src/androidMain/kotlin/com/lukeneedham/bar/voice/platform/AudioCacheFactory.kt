package com.lukeneedham.bar.voice.platform

import android.content.Context
import java.io.File

/** Where the clips of the cloud voice are kept, and how much room they get: the cache directory, which the system may also clear. */
object AudioCacheFactory {
    private const val directoryName = "voice-clips"

    /** 50 MB is hours of speech as mp3. */
    private const val maxBytes = 50L * 1024 * 1024

    fun create(context: Context): FileAudioCache = FileAudioCache(File(context.cacheDir, directoryName), maxBytes)
}
