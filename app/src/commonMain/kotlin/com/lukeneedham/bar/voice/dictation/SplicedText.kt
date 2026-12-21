package com.lukeneedham.bar.voice.dictation

/** A text with something inserted into it, and where the cursor then is. */
data class SplicedText(val text: String, val cursor: Int)
