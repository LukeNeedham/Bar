package com.lukeneedham.bar.voice.models

/** Where a chat request goes: the full chat completions address, the key (maybe empty) and the model name. */
data class LlmTarget(
    val url: String,
    val apiKey: String,
    val model: String,
)
