package com.lukeneedham.bar.voice.bike

import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

/**
 * The [Speaker] of the bar's Command: it makes no sound, since only Bike Mode speaks, and puts what it would have said on the
 * [board], which the bar shows in its middle. Like the silent speaker before it, both calls return at once.
 */
class CaptionSpeaker(
    private val board: CaptionBoard,
    private val textOf: suspend (StringResource, List<Any>) -> String = { resource, args -> getString(resource, *args.toTypedArray()) },
) : Speaker {

    override suspend fun say(phrase: Phrase, vararg args: Any) {
        speakText(textOf(phrase.resource, args.toList()))
    }

    override suspend fun speakText(text: String) {
        if (text.isNotBlank()) board.show(text)
    }

    /** A command that is cut short takes its words with it. */
    override fun stop() {
        board.clear()
    }
}
