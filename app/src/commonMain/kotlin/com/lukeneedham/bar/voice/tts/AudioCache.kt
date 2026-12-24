package com.lukeneedham.bar.voice.tts

/** Keeps the audio that a cloud voice made, so that a text that is spoken again is not fetched again. Never throws. */
interface AudioCache {
    suspend fun get(key: String): SynthesisResult.Audio?

    suspend fun put(key: String, audio: SynthesisResult.Audio)
}
