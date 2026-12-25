package com.lukeneedham.bar.voice.bike

/** Carries out what was said, the way Bike Mode does, and speaks the answer. Never throws. */
interface CommandRunner {
    /** [command] is what the book matched, null when it matched nothing and the language model is to be asked about [transcript]. */
    suspend fun run(command: VoiceCommand?, transcript: String): RunReport

    /** Cuts off what is being said. */
    fun stop()
}
