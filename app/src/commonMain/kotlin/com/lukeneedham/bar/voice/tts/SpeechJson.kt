package com.lukeneedham.bar.voice.tts

import kotlinx.serialization.json.Json

object SpeechJson {
    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        explicitNulls = false
    }
}
