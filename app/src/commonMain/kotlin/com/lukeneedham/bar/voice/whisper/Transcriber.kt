package com.lukeneedham.bar.voice.whisper

/** Turns a WAV recording into text with a Whisper endpoint. */
interface Transcriber {
    suspend fun transcribe(wav: ByteArray, endpoint: WhisperEndpoint, hints: List<String>, timeoutMs: Long): TranscribeResult
}
