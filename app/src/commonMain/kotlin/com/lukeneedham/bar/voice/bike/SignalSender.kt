package com.lukeneedham.bar.voice.bike

/** Hands a recorded voice message to Signal, which has no API for it. */
interface SignalSender {
    /** True when Signal sent it. Brings Bike Mode back to the front either way. */
    suspend fun send(contact: String, filePath: String): Boolean

    fun cancel()
}
