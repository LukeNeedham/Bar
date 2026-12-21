package com.lukeneedham.bar.voice.bike

/** A [Speaker] that says nothing and plays no sound: what the bar's Command uses, since only Bike Mode speaks. */
class SilentSpeaker : Speaker {
    override suspend fun say(phrase: Phrase, vararg args: Any) = Unit

    override suspend fun speakText(text: String) = Unit

    override fun stop() = Unit
}
