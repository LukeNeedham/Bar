package com.lukeneedham.bar.voice.tts

/** One request to a cloud voice, built without the network so that it can be tested: a POST of [body] as JSON. */
data class SpeechRequest(
    val url: String,
    val headers: Map<String, String>,
    val body: String,
)
