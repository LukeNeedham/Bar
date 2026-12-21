package com.lukeneedham.bar.voice.whisper

import com.lukeneedham.bar.voice.bike.BikeSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WhisperTest {
    private val json = WhisperJson.json

    @Test
    fun dtoWithTextMapsToTranscription() {
        val dto = json.decodeFromString(TranscriptionDto.serializer(), """{"text":"  play some music ","extra":1}""")
        assertEquals(Transcription("play some music"), dto.toDomain())
    }

    @Test
    fun dtoWithMissingOrBlankTextMapsToNull() {
        assertNull(json.decodeFromString(TranscriptionDto.serializer(), "{}").toDomain())
        assertNull(json.decodeFromString(TranscriptionDto.serializer(), """{"text":"  "}""").toDomain())
        assertNull(json.decodeFromString(TranscriptionDto.serializer(), """{"text":null}""").toDomain())
    }

    @Test
    fun errorBodyMapsToNullAndKeepsTheMessage() {
        val dto = json.decodeFromString(TranscriptionDto.serializer(), """{"error":{"message":"bad key","type":"auth"}}""")
        assertNull(dto.toDomain())
        assertEquals("bad key", dto.error?.message)
    }

    @Test
    fun whisperIsChosenOnlyWithAKeyAndNetwork() {
        val whisper = SpeechEngine.Whisper
        assertEquals(SpeechEngine.Whisper, SpeechEngineChooser.choose(whisper, hasKey = true, isOnline = true))
        assertEquals(SpeechEngine.Phone, SpeechEngineChooser.choose(whisper, hasKey = false, isOnline = true))
        assertEquals(SpeechEngine.Phone, SpeechEngineChooser.choose(whisper, hasKey = true, isOnline = false))
        assertEquals(SpeechEngine.Phone, SpeechEngineChooser.choose(SpeechEngine.Phone, hasKey = true, isOnline = true))
    }

    @Test
    fun bufferNeverGrowsPastItsCap() {
        val buffer = PcmBuffer(maxBytes = 10)
        assertFalse(buffer.append(ByteArray(6) { 1 }, 6))
        assertTrue(buffer.append(ByteArray(6) { 2 }, 6))
        assertEquals(10, buffer.size)
        assertTrue(buffer.append(ByteArray(4), 4))
        assertEquals(listOf<Byte>(1, 1, 1, 1, 1, 1, 2, 2, 2, 2), buffer.toByteArray().toList())
    }

    @Test
    fun capFitsUnderTheUploadLimit() {
        assertTrue(WhisperConfig.maxPcmBytes < 25 * 1024 * 1024)
    }

    @Test
    fun wavHasAHeaderOfTheRightSizes() {
        val wav = WavEncoder.encode(ByteArray(100), 16_000)
        assertEquals(144, wav.size)
        assertEquals("RIFF", wav.copyOfRange(0, 4).decodeToString())
        assertEquals("WAVE", wav.copyOfRange(8, 12).decodeToString())
        assertEquals(100, wav[40].toInt())
        assertEquals(0x80, wav[24].toInt() and 0xFF)
        assertEquals(0x3E, wav[25].toInt())
    }

    @Test
    fun endpointFillsInDefaults() {
        val endpoint = BikeSettings(whisperApiKey = " key ", whisperLanguage = " ").toWhisperEndpoint()
        assertEquals(WhisperConfig.defaultBaseUrl, endpoint.baseUrl)
        assertEquals(WhisperConfig.defaultModel, endpoint.model)
        assertEquals("key", endpoint.apiKey)
        assertNull(endpoint.language)
        assertEquals("http://host/v1", BikeSettings(whisperBaseUrl = "http://host/v1/", whisperLanguage = "de").toWhisperEndpoint().baseUrl)
    }
}
