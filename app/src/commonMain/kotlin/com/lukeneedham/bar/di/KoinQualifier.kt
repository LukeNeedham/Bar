package com.lukeneedham.bar.di

/** The names that tell apart two bindings of one type: `named(KoinQualifier.X)`. */
object KoinQualifier {
    /** The speech recognizer of Dictate: silent, and it never ends by itself. */
    const val dictationSpeech = "dictationSpeech"

    /** The speech recognizer of Command: silent, where the one of Bike Mode sounds a cue. */
    const val commandSpeech = "commandSpeech"

    /** The speaker of Command, which says nothing: only Bike Mode speaks. */
    const val silentSpeaker = "silentSpeaker"

    /** The command executor and the voice message flow of Command, which use the silent speaker. */
    const val commandExecutor = "commandExecutor"
    const val commandMessages = "commandMessages"
}
