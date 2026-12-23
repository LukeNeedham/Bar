package com.lukeneedham.bar.voice.whisper

/** Records the microphone as mono 16-bit PCM at [WhisperConfig.sampleRate]. */
interface AudioRecorder {
    /** Starts recording from [source]. Throws when the microphone cannot be opened. */
    fun start(source: MicSource)

    /** Ends the recording and returns the audio, which is never longer than [WhisperConfig.maxRecordingMs]. Null when nothing was recording. */
    fun stop(): ByteArray?

    /** Ends the recording and drops the audio. */
    fun cancel()
}
