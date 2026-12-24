package com.lukeneedham.bar.voice.chat

import android.content.Context
import androidx.room.Room
import com.lukeneedham.bar.BuildConfig
import com.lukeneedham.common.logger.Logger
import java.io.File
import java.io.RandomAccessFile

/**
 * Opens the [ChatDatabase]. A debug build brings a newer file back with [ChatDowngrade] (which drops its rows), so the file is first copied
 * aside, with its `-wal` and `-shm`, to `chat.db.v<its version>.bak`. A release build never downgrades.
 */
object ChatDatabaseFactory {

    fun create(context: Context): ChatDatabase {
        val builder = Room.databaseBuilder(context, ChatDatabase::class.java, ChatDatabase.fileName)
        if (BuildConfig.DEBUG) {
            copyNewerFileAside(context.getDatabasePath(ChatDatabase.fileName))
            builder.addMigrations(*ChatDowngrade.migrations())
        }
        return builder.build()
    }

    private fun copyNewerFileAside(file: File) {
        try {
            val version = versionOf(file) ?: return
            if (version <= ChatDatabase.version) return
            val aside = File(file.parentFile, "${file.name}.v$version.bak")
            if (aside.exists()) return
            Logger.w("The conversation database is of version $version, newer than ${ChatDatabase.version}: copying it aside", tag = "BikeMode")
            listOf("", "-wal", "-shm").forEach { suffix ->
                val source = File(file.path + suffix)
                if (source.exists()) source.copyTo(File(aside.path + suffix), overwrite = true)
            }
        } catch (e: Exception) {
            Logger.e("Could not copy the newer conversation database aside", e, tag = "BikeMode")
        }
    }

    /** The version that SQLite keeps at byte 60 of the file (`user_version`, which Room uses), or null when there is no file. */
    private fun versionOf(file: File): Int? {
        if (!file.exists() || file.length() < headerBytes) return null
        RandomAccessFile(file, "r").use { access ->
            access.seek(versionOffset)
            return access.readInt()
        }
    }

    private const val versionOffset = 60L
    private const val headerBytes = 64L
}
