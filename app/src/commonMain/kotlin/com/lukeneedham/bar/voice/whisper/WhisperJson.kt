package com.lukeneedham.bar.voice.whisper

import kotlinx.serialization.json.Json

object WhisperJson {
    /** Lenient, so that no answer of the endpoint can crash the app. */
    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        explicitNulls = false
    }
}
