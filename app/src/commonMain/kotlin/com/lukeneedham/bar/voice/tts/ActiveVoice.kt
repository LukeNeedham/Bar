package com.lukeneedham.bar.voice.tts

/** Which voice speaks now: null is the phone's own voice. It is the active model of the voice job. */
interface ActiveVoice {
    suspend fun current(): VoiceSelection?
}
