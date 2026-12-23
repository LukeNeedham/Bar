package com.lukeneedham.bar.voice.whisper

sealed interface TranscribeResult {
    data class Text(val text: String) : TranscribeResult

    /** The call worked and nothing was heard. */
    data object Empty : TranscribeResult

    /** No network, a timeout or an error answer: the audio is still worth keeping. [reason] says which ("HTTP 401: Invalid API key"). */
    data class Failed(val reason: String) : TranscribeResult
}
