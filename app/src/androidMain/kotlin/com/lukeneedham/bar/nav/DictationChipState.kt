package com.lukeneedham.bar.nav

/** What the chip above the keyboard says. While nothing is going on and nothing is to be said, there is no chip. */
sealed interface DictationChipState {
    /** Recording: how long so far, and how loud the voice is (0 to 1). */
    data class Listening(val elapsedMs: Long, val level: Float) : DictationChipState

    /** The recording is over and the text is on its way. */
    data object Working : DictationChipState

    /** The text went in: its start, and whether it can still be taken back. */
    data class Inserted(val preview: String, val canUndo: Boolean) : DictationChipState

    /** The text could not go into the field and is on the clipboard. */
    data object Copied : DictationChipState

    /** Nothing was heard. */
    data object NotHeard : DictationChipState
}
