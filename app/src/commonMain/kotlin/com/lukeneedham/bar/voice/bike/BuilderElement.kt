package com.lukeneedham.bar.voice.bike

/** One piece of a phrase of the command book, as the command builder of the test page offers it. */
sealed interface BuilderElement {
    /** One of [options] is said (a word, or several words that are one option, such as "any music"). */
    data class Words(val options: List<String>) : BuilderElement

    /** The free part of the phrase, named in the book (`{query}`). */
    data class Slot(val name: String) : BuilderElement
}
