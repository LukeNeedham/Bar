package com.lukeneedham.bar.voice.tts

/** Answers from the [cache] when the same text was already made with the same voice, and asks [inner] (and keeps the audio) when not. A failure is never kept. */
class CachingSpeechSynthesizer(
    private val inner: SpeechSynthesizer,
    private val cache: AudioCache,
) : SpeechSynthesizer {

    override suspend fun synthesize(text: String, voice: VoiceSelection): SynthesisResult {
        val key = SpeechCacheKey.of(text, voice)
        cache.get(key)?.let { return it }
        val result = inner.synthesize(text, voice)
        if (result is SynthesisResult.Audio) cache.put(key, result)
        return result
    }
}
