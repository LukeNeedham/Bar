package com.lukeneedham.bar.voice.whisper

/** What was said. */
data class Transcription(val text: String)

/** Null when the answer holds no text: an error body, or nothing was heard. */
fun TranscriptionDto.toDomain(): Transcription? {
    val clean = text?.trim()
    return if (clean.isNullOrEmpty()) null else Transcription(clean)
}
