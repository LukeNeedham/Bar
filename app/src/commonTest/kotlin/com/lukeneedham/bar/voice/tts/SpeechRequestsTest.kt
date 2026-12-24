package com.lukeneedham.bar.voice.tts

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SpeechRequestsTest {
    private val openAi = VoiceSelection(VoiceProvider.OpenAi, "", " sk-test ", "", "")
    private val elevenLabs = VoiceSelection(VoiceProvider.ElevenLabs, "", "xi-test", "", "")

    @Test
    fun openAiRequestUsesTheSpeechEndpointWithDefaults() {
        val request = OpenAiSpeechRequests.build("Hello \"there\"", openAi)
        assertEquals("https://api.openai.com/v1/audio/speech", request.url)
        assertEquals(mapOf("Authorization" to "Bearer sk-test"), request.headers)
        assertEquals(
            """{"model":"gpt-4o-mini-tts","input":"Hello \"there\"","voice":"coral","response_format":"mp3"}""",
            request.body,
        )
    }

    @Test
    fun openAiRequestUsesTheChosenModelVoiceAndAddress() {
        val chosen = openAi.copy(baseUrl = "https://proxy.example/v1/", model = "tts-1", voice = "onyx")
        val request = OpenAiSpeechRequests.build("Hi", chosen)
        assertEquals("https://proxy.example/v1/audio/speech", request.url)
        assertTrue(request.body.contains("\"model\":\"tts-1\""))
        assertTrue(request.body.contains("\"voice\":\"onyx\""))
    }

    @Test
    fun elevenLabsRequestPutsTheVoiceIdInThePathAndTheKeyInAHeader() {
        val request = ElevenLabsSpeechRequests.build("Hello", elevenLabs.copy(voice = "abc123"))
        assertEquals("https://api.elevenlabs.io/v1/text-to-speech/abc123?output_format=mp3_44100_128", request.url)
        assertEquals(mapOf("xi-api-key" to "xi-test"), request.headers)
        assertEquals("""{"text":"Hello","model_id":"eleven_flash_v2_5"}""", request.body)
    }

    @Test
    fun everyProviderHasAClientAndTheRouterPicksByProvider() = kotlinx.coroutines.test.runTest {
        val calls = mutableListOf<VoiceProvider>()
        val clients = VoiceProvider.entries.associateWith { provider ->
            object : SpeechSynthesizer {
                override suspend fun synthesize(text: String, voice: VoiceSelection): SynthesisResult {
                    calls += provider
                    return SynthesisResult.Failed(provider.name)
                }
            }
        }
        val router = RoutingSpeechSynthesizer(clients)
        assertEquals(SynthesisResult.Failed("ElevenLabs"), router.synthesize("a", elevenLabs))
        assertEquals(SynthesisResult.Failed("OpenAi"), router.synthesize("a", openAi))
        assertEquals(listOf(VoiceProvider.ElevenLabs, VoiceProvider.OpenAi), calls)
        assertEquals(SynthesisResult.Failed("No client for OpenAi"), RoutingSpeechSynthesizer(emptyMap()).synthesize("a", openAi))
    }
}
