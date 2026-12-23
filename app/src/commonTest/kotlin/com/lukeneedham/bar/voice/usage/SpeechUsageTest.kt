package com.lukeneedham.bar.voice.usage

import com.lukeneedham.bar.voice.whisper.TranscriptionInputTokensDto
import com.lukeneedham.bar.voice.whisper.TranscriptionUsageDto
import com.lukeneedham.bar.voice.whisper.WhisperProvider
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SpeechUsageTest {

    private val pricing = SpeechPricing()

    private fun assertClose(expected: Double, actual: Double?) {
        assertNotNull(actual)
        assertTrue(abs(expected - actual) < 1e-9, "expected $expected but was $actual")
    }

    @Test
    fun groqIsBilledByTheHourWithATenSecondMinimum() {
        assertClose(0.04 * 60 / 3600, pricing.costUsd("whisper-large-v3-turbo", 60.0, null))
        assertClose(0.04 * 10 / 3600, pricing.costUsd("whisper-large-v3-turbo", 2.0, null))
    }

    @Test
    fun whisperOneIsBilledByTheMinuteFromTheSecondsTheServiceReports() {
        assertClose(0.006, pricing.costUsd("whisper-1", 12.0, TranscriptionUsageDto(seconds = 60.0)))
    }

    @Test
    fun gpt4oIsBilledByTokens() {
        val usage = TranscriptionUsageDto(
            inputTokens = 1_100_000,
            outputTokens = 100_000,
            inputTokenDetails = TranscriptionInputTokensDto(audioTokens = 1_000_000, textTokens = 100_000),
        )
        // 1M audio in at 6, 0.1M text in at 2.5, 0.1M out at 10
        assertClose(6.0 + 0.25 + 1.0, pricing.costUsd("gpt-4o-transcribe", 30.0, usage))
        assertNull(pricing.costUsd("gpt-4o-transcribe", 30.0, null))
    }

    @Test
    fun anUnknownModelHasNoPrice() {
        assertNull(pricing.costUsd("some-new-model", 30.0, null))
    }

    @Test
    fun callsAreAddedPerModelAndSurviveTheStoredText() {
        fun call(model: String, seconds: Double, cost: Double?) =
            SpeechCall(WhisperProvider.Groq, model, seconds, inputTokens = null, outputTokens = null, costUsd = cost)

        var totals = emptyList<SpeechUsageTotal>()
        totals = SpeechUsageLedger.add(totals, call("a", 10.0, 0.5))
        totals = SpeechUsageLedger.add(totals, call("b", 5.0, null))
        totals = SpeechUsageLedger.add(totals, call("a", 20.0, 0.25))

        assertEquals(listOf("a", "b"), totals.map { it.model })
        assertEquals(2, totals[0].requests)
        assertEquals(30.0, totals[0].audioSeconds)
        assertEquals(0.75, totals[0].costUsd)
        assertTrue(totals[1].hasUnpricedCalls)
        assertEquals(totals, SpeechUsageLedger.decode(SpeechUsageLedger.encode(totals)))
        assertEquals(emptyList(), SpeechUsageLedger.decode("not json"))
    }

    @Test
    fun numbersAreFormattedPlainly() {
        assertEquals("3.2", SpeechUsageFormatter.minutes(192.0))
        assertEquals("0.0021", SpeechUsageFormatter.dollars(0.00212))
        assertEquals("1.25", SpeechUsageFormatter.dollars(1.25))
        assertEquals("0.0000", SpeechUsageFormatter.dollars(0.0))
        assertEquals("1,234,567", SpeechUsageFormatter.count(1_234_567))
        assertEquals("12", SpeechUsageFormatter.count(12))
    }
}
