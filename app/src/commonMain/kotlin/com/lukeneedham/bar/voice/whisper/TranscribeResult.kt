package com.lukeneedham.bar.voice.whisper

sealed interface TranscribeResult {
    data class Text(val text: String) : TranscribeResult

    /** The call worked and nothing was heard. */
    data object Empty : TranscribeResult

    /** No network, a timeout or an error answer: the audio is still worth keeping. */
    data object Failed : TranscribeResult
}
