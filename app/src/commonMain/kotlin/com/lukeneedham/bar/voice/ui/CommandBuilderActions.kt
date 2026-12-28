package com.lukeneedham.bar.voice.ui

/** What the command builder of the test page can be told to do. */
data class CommandBuilderActions(
    /** Adds a word that the book offers. */
    val onWord: (String) -> Unit = {},
    val onSlotTextChange: (String) -> Unit = {},
    /** Adds the text that was typed as the free part called so. */
    val onAddSlot: (String) -> Unit = {},
    /** Removes the token at the index and everything added after it. */
    val onRemove: (Int) -> Unit = {},
)
