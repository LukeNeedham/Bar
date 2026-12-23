package com.lukeneedham.bar.voice.whisper

/** Which microphone input is recorded. Phones differ in what they do to each. */
enum class MicSource {
    /** Android's input for speech recognition, which may filter noise (and quiet speech with it). */
    VoiceRecognition,

    /** The plain microphone, with no voice processing. */
    Plain,
}
