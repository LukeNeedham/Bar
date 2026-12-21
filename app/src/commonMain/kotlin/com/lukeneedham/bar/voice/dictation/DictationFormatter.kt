package com.lukeneedham.bar.voice.dictation

/**
 * The only words Dictate handles, since the phone's recognizer does not turn them into layout: "new line" and "new paragraph".
 * Punctuation names are left out on purpose: said as words in a sentence ("the period of time") they would be mangled.
 */
object DictationFormatter {

    private val paragraph = Regex("\\s*\\bnew paragraph\\b\\s*", RegexOption.IGNORE_CASE)
    private val line = Regex("\\s*\\bnew ?line\\b\\s*", RegexOption.IGNORE_CASE)

    fun format(transcript: String): String =
        line.replace(paragraph.replace(transcript.trim(), "\n\n"), "\n")
}
