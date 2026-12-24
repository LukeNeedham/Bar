package com.lukeneedham.bar.voice.dictation

/**
 * Checks what the language model sent back: it may only have changed punctuation, spacing and capitals. A model that rewords what was said,
 * or answers it, or drops a line break, is not trusted and its text is thrown away.
 */
object DictationWordGuard {

    fun keepsWords(original: String, tidied: String): Boolean =
        words(original) == words(tidied) && original.count { it == '\n' } == tidied.count { it == '\n' }

    private fun words(text: String): String = text.filter { it.isLetterOrDigit() }.lowercase()
}
