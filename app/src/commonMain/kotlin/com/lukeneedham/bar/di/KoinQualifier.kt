package com.lukeneedham.bar.di

/** The names that tell apart two bindings of one type: `named(KoinQualifier.X)`. */
object KoinQualifier {
    /** The speech recognizer of Dictate, which is silent where the one of Command sounds a cue. */
    const val dictationSpeech = "dictationSpeech"
}
