package com.lukeneedham.bar.voice.whisper

/** The old per-service credentials, as stored by earlier builds: only read by the import of the models (see `ModelImport`). */
data class WhisperProfile(
    val baseUrl: String = "",
    val model: String = "",
    val apiKey: String = "",
)
