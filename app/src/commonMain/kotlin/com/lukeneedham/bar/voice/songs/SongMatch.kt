package com.lukeneedham.bar.voice.songs

/** How sure Bar is about which candidate was asked for. */
sealed interface SongMatch {
    /** One candidate explains the words, and clearly better than the others. */
    data class Confident(val candidate: SongCandidate) : SongMatch

    /** No candidate stands out: [options] (best first, two or three) are to be asked about. */
    data class Unsure(val options: List<SongCandidate>) : SongMatch

    /** Nothing explains what was said at all. */
    data object None : SongMatch
}
