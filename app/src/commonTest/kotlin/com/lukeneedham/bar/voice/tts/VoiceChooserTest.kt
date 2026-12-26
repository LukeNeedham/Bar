package com.lukeneedham.bar.voice.tts

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class VoiceChooserTest {
    private val voice = VoiceSelection(VoiceProvider.OpenAi, "", "key", "", "")

    @Test
    fun cloudVoiceOnlyWithAKeyAndNetwork() {
        assertEquals(voice.resolved(), VoiceChooser.choose(voice, isOnline = true))
        assertNull(VoiceChooser.choose(voice, isOnline = false))
        assertNull(VoiceChooser.choose(voice.copy(apiKey = "  "), isOnline = true))
        assertNull(VoiceChooser.choose(null, isOnline = true))
    }

    @Test
    fun resolvedFillsBlanksFromTheProvider() {
        val resolved = voice.resolved()
        assertEquals("gpt-4o-mini-tts", resolved.model)
        assertEquals("coral", resolved.voice)
        assertEquals("https://api.openai.com/v1", resolved.baseUrl)
    }
}
