package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.bike.CapturingSpeaker
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class CapturingSpeakerTest {
    @Test
    fun itKeepsWhatWasSaidInOrderAndForgetsItOnClear() = runTest {
        val speaker = CapturingSpeaker()
        speaker.speakText("First.")
        speaker.speakText("Second.")
        assertEquals(listOf("First.", "Second."), speaker.lines)
        speaker.clear()
        assertEquals(emptyList(), speaker.lines)
    }
}
