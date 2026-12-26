package com.lukeneedham.bar.voice.bike

import org.jetbrains.compose.resources.getString

/** A [Speaker] that makes no sound and keeps what it was asked to say, in order: what a command would say, to be said on demand. */
class CapturingSpeaker : Speaker {

    private val said = mutableListOf<String>()

    /** What was said since the last [clear]. */
    val lines: List<String>
        get() = said.toList()

    fun clear() {
        said.clear()
    }

    override suspend fun say(phrase: Phrase, vararg args: Any) {
        said += getString(phrase.resource, *args)
    }

    override suspend fun speakText(text: String) {
        said += text
    }

    override fun stop() = Unit
}
