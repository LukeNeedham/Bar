package com.lukeneedham.bar.voice.tts

/** Decides whether a text is spoken by the cloud voice or the phone's. */
object VoiceChooser {
    /** The cloud voice, only when one is chosen, has a key and the phone is online: otherwise null, and the phone's voice speaks. */
    fun choose(selection: VoiceSelection?, isOnline: Boolean): VoiceSelection? {
        val resolved = selection?.resolved() ?: return null
        return if (resolved.apiKey.isNotEmpty() && isOnline) resolved else null
    }
}
