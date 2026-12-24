package com.lukeneedham.bar.voice.dictation

/** Puts a transcript into the way the user types, where that takes judgement. */
interface DictationStyler {
    /** The restyled text, or null when it cannot be done (switched off, no language model, no signal, a slow answer): the caller types what it has. */
    suspend fun restyle(text: String): String?
}
