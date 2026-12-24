package com.lukeneedham.bar.voice.tts

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
import kotlinx.coroutines.test.runTest

class CachingSpeechSynthesizerTest {
    private val voice = VoiceSelection(VoiceProvider.OpenAi, "", "key", "", "")

    private class MemoryCache : AudioCache {
        val clips = mutableMapOf<String, SynthesisResult.Audio>()
        override suspend fun get(key: String) = clips[key]
        override suspend fun put(key: String, audio: SynthesisResult.Audio) {
            clips[key] = audio
        }
    }

    private class CountingSynth(var result: SynthesisResult) : SpeechSynthesizer {
        var calls = 0
        override suspend fun synthesize(text: String, voice: VoiceSelection): SynthesisResult {
            calls++
            return result
        }
    }

    private val audio = SynthesisResult.Audio(byteArrayOf(1, 2, 3), SpeechAudioFormat.Mp3)
    private val cache = MemoryCache()
    private val inner = CountingSynth(audio)
    private val synth = CachingSpeechSynthesizer(inner, cache)

    @Test
    fun theSameTextWithTheSameVoiceIsFetchedOnce() = runTest {
        assertSame(audio, synth.synthesize("Timer set", voice))
        assertSame(audio, synth.synthesize("Timer set", voice))
        assertEquals(1, inner.calls)
    }

    @Test
    fun anotherTextOrVoiceIsFetchedAgain() = runTest {
        synth.synthesize("Timer set", voice)
        synth.synthesize("Timer cancelled", voice)
        synth.synthesize("Timer set", voice.copy(voice = "onyx"))
        synth.synthesize("Timer set", voice.copy(model = "tts-1"))
        synth.synthesize("Timer set", voice.copy(provider = VoiceProvider.ElevenLabs))
        assertEquals(5, inner.calls)
    }

    @Test
    fun theKeyOfTheAccountIsNotPartOfTheCacheKey() {
        assertEquals(SpeechCacheKey.of("Hi", voice), SpeechCacheKey.of("Hi", voice.copy(apiKey = "another")))
        assertEquals(SpeechCacheKey.of("Hi", voice), SpeechCacheKey.of("Hi", voice.resolved()))
        assertNotEquals(SpeechCacheKey.of("Hi", voice), SpeechCacheKey.of("Hi!", voice))
    }

    @Test
    fun aFailureIsNotKept() = runTest {
        inner.result = SynthesisResult.Failed("boom")
        assertEquals(SynthesisResult.Failed("boom"), synth.synthesize("Timer set", voice))
        inner.result = audio
        assertSame(audio, synth.synthesize("Timer set", voice))
        assertEquals(2, inner.calls)
    }
}
