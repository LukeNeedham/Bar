package com.lukeneedham.bar.voice.tts

/** The answer of a cloud voice: the audio of the text, or why there is none. */
sealed interface SynthesisResult {
    class Audio(val bytes: ByteArray, val format: SpeechAudioFormat) : SynthesisResult

    data class Failed(val reason: String) : SynthesisResult
}
