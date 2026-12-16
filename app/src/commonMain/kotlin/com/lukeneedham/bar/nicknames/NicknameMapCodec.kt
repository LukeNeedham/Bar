package com.lukeneedham.bar.nicknames

import com.lukeneedham.common.logger.Logger
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

/** Turns the nicknames by package name into the text that is stored, and back. Never throws: text that cannot be read is no nicknames. */
object NicknameMapCodec {
    private val json = Json { ignoreUnknownKeys = true }
    private val serializer = MapSerializer(String.serializer(), String.serializer())

    fun encode(nicknames: Map<String, String>): String = json.encodeToString(serializer, nicknames)

    fun decode(text: String?): Map<String, String> {
        if (text.isNullOrBlank()) return emptyMap()
        return try {
            json.decodeFromString(serializer, text)
        } catch (e: Exception) {
            Logger.e("Could not read the nicknames", e, tag = "Nicknames")
            emptyMap()
        }
    }
}
