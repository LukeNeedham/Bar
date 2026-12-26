package com.lukeneedham.bar.voice.bike

/** Carries out what was said, the way Bike Mode does, and says the answer: two separate things, each on demand. Never throws. */
interface CommandRunner {
    /**
     * Carries the command out for real, without a sound, and keeps what it would say. [command] is what the book matched, null when it matched
     * nothing and the language model is to be asked about [transcript].
     */
    suspend fun carryOut(command: VoiceCommand?, transcript: String): RunReport

    /** Says [lines], one after the other, with the voice of the app: what the provider makes of them, the cloud voice when one is in use. */
    suspend fun speak(lines: List<String>)

    /** Cuts off what is being said. */
    fun stop()
}
