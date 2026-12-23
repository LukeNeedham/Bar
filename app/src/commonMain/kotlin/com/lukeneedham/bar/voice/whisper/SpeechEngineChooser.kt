package com.lukeneedham.bar.voice.whisper

/** Picks the engine of one recording. */
object SpeechEngineChooser {
    /** Whisper only when it is the preference and can work now: with no key or no network, the phone's recognizer does. */
    fun choose(preferred: SpeechEngine, hasKey: Boolean, isOnline: Boolean): SpeechEngine =
        if (preferred == SpeechEngine.Whisper && hasKey && isOnline) SpeechEngine.Whisper else SpeechEngine.Phone
}
