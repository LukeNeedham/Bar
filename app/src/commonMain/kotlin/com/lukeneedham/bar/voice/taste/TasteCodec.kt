package com.lukeneedham.bar.voice.taste

import kotlinx.serialization.json.Json

/** Turns the kept [MusicTaste] into text and back. What cannot be read (a build that changed the shape) is an empty one, never a crash. */
object TasteCodec {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    fun encode(taste: MusicTaste): String = json.encodeToString(MusicTaste.serializer(), taste)

    fun decode(text: String?): MusicTaste {
        if (text.isNullOrBlank()) return MusicTaste()
        return try {
            json.decodeFromString(MusicTaste.serializer(), text)
        } catch (e: IllegalArgumentException) {
            MusicTaste()
        }
    }
}
