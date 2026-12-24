package com.lukeneedham.bar.voice.models

import com.lukeneedham.bar.voice.whisper.WhisperEndpoint

/** Where one recording goes: [endpoint] is null for the phone's own recognizer; [isReady] is false when the account lacks its key or address. */
data class SpeechTarget(
    val endpoint: WhisperEndpoint?,
    val isReady: Boolean,
    /** The name of the account that is not ready, for the message. */
    val accountName: String = "",
) {
    val isOnDevice: Boolean
        get() = endpoint == null
}
