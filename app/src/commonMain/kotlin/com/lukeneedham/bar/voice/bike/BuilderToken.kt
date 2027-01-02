package com.lukeneedham.bar.voice.bike

/** One thing that was added to the command being built: a word that the book offers, or the text of a free part. */
sealed interface BuilderToken {
    /** What it adds to the text of the command. */
    val text: String

    data class Word(override val text: String) : BuilderToken

    /** The text of the free part called [name]. */
    data class Slot(val name: String, override val text: String) : BuilderToken
}
