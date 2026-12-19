package com.lukeneedham.bar.nav

/** What a touch on the chip does. */
class DictationChipCallbacks(
    /** Drops the recording without inserting. */
    val onClose: () -> Unit = {},
    val onUndo: () -> Unit = {},
    val onTryAgain: () -> Unit = {},
)
