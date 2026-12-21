package com.lukeneedham.bar.voice.whisper

/** Which recognizer turns speech into text. */
enum class SpeechEngine {
    /** Records the audio and sends it to the Whisper endpoint of the settings. */
    Whisper,

    /** The phone's own recognizer: works with no network and no key. */
    Phone,
}
