package com.lukeneedham.bar.voice.bike

/** Speaks to the rider with text to speech. Both calls return when the speech is over. */
interface Speaker {
    suspend fun say(phrase: Phrase, vararg args: Any)

    suspend fun speakText(text: String)

    fun stop()
}
