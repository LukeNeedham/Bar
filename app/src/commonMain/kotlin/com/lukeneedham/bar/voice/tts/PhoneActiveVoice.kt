package com.lukeneedham.bar.voice.tts

/** The phone's own voice, until a cloud voice can be chosen. */
class PhoneActiveVoice : ActiveVoice {
    override suspend fun current(): VoiceSelection? = null
}
