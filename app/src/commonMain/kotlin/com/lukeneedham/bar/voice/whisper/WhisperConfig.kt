package com.lukeneedham.bar.voice.whisper

/** The fixed numbers of the Whisper engine. */
object WhisperConfig {
    const val defaultBaseUrl = "https://api.groq.com/openai/v1"
    const val defaultModel = "whisper-large-v3-turbo"

    /** 16 kHz mono 16-bit: all that speech recognition needs, 32 KB for a second of speech. */
    const val sampleRate = 16_000
    const val bytesPerSample = 2

    /** A recording ends by itself at this length: 2 minutes is 3.8 MB, far under the 25 MB that OpenAI and Groq accept. */
    const val maxRecordingMs = 120_000
    const val maxPcmBytes = sampleRate / 1000 * maxRecordingMs * bytesPerSample

    /** Command waits for the answer, so it gives up sooner than Dictate. */
    const val commandTimeoutMs = 15_000L
    const val dictateTimeoutMs = 60_000L

    fun timeoutMs(use: SpeechUse): Long = if (use == SpeechUse.Command) commandTimeoutMs else dictateTimeoutMs
}
