package com.lukeneedham.bar.voice.bike

/** Records a voice message to a file in the app's storage. */
interface MessageRecorder {
    fun start(): Boolean

    /** Ends the recording, or null if it failed or was empty. */
    fun stop(): RecordedMessage?

    fun cancel()

    fun discard(message: RecordedMessage)

    /** Moves the message to where it stays: the recorder deletes what it recorded earlier and did not keep. */
    fun keep(message: RecordedMessage): RecordedMessage
}
