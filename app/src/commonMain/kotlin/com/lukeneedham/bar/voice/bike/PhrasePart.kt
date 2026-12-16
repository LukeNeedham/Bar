package com.lukeneedham.bar.voice.bike

/** How a [PhrasePart] is shown on the cheat sheet. */
enum class PhrasePartKind {
    /** Has to be said. */
    Required,

    /** May be left out. */
    Optional,

    /** The free part of the phrase: a song, a place, a contact. */
    Slot,
}

/** One piece of a phrase of the command book, ready to show: the alternatives of a choice are already joined with " / ". */
data class PhrasePart(
    val text: String,
    val kind: PhrasePartKind,
)
