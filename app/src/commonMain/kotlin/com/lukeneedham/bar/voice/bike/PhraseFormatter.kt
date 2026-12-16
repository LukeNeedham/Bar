package com.lukeneedham.bar.voice.bike

/**
 * Turns a phrase of the command book (the syntax is explained in [PhraseCompiler]) into [PhrasePart]s that a person can read,
 * instead of regular expression input.
 */
internal class PhraseFormatter {

    fun format(phrase: String): List<PhrasePart> {
        val parts = mutableListOf<PhrasePart>()
        var index = 0
        while (index < phrase.length) {
            when (phrase[index]) {
                ' ' -> index++
                '[' -> {
                    val end = closing(phrase, index, ']')
                    parts += PhrasePart(choice(phrase.substring(index + 1, end)), PhrasePartKind.Optional)
                    index = end + 1
                }
                '(' -> {
                    val end = closing(phrase, index, ')')
                    parts += PhrasePart(choice(phrase.substring(index + 1, end)), PhrasePartKind.Required)
                    index = end + 1
                }
                '{' -> {
                    val end = closing(phrase, index, '}')
                    parts += PhrasePart("<${phrase.substring(index + 1, end).trim()}>", PhrasePartKind.Slot)
                    index = end + 1
                }
                else -> {
                    var end = index
                    while (end < phrase.length && phrase[end] != ' ') end++
                    parts += PhrasePart(choice(phrase.substring(index, end)), PhrasePartKind.Required)
                    index = end
                }
            }
        }
        return parts
    }

    private fun closing(phrase: String, open: Int, close: Char): Int {
        val end = phrase.indexOf(close, open)
        require(end != -1) { "Unclosed '${phrase[open]}' in phrase: $phrase" }
        return end
    }

    private fun choice(text: String): String = text.split('|').joinToString(separator = " / ") { it.trim() }
}
