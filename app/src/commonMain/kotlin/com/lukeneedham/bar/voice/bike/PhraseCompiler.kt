package com.lukeneedham.bar.voice.bike

/**
 * Turns a phrase from the command book into a [Regex] that matches a normalized transcript with a space put in front of it.
 *
 * - `word` is required, `[word]` is optional, `(a|b c)` is a choice, `[a|b]` an optional choice.
 * - `{name}` captures the rest of the words: the only capture group in the result.
 */
internal class PhraseCompiler {

    fun compile(phrase: String): Regex {
        val pattern = StringBuilder("^")
        var index = 0
        while (index < phrase.length) {
            val char = phrase[index]
            when {
                char == ' ' -> index++
                char == '[' -> {
                    val end = closing(phrase, index, ']')
                    pattern.append("(?: ").append(choice(phrase.substring(index + 1, end))).append(")?")
                    index = end + 1
                }
                char == '(' -> {
                    val end = closing(phrase, index, ')')
                    pattern.append(" ").append(choice(phrase.substring(index + 1, end)))
                    index = end + 1
                }
                char == '{' -> {
                    index = closing(phrase, index, '}') + 1
                    pattern.append(" (.+)")
                }
                else -> {
                    var end = index
                    while (end < phrase.length && phrase[end] != ' ') end++
                    pattern.append(" ").append(choice(phrase.substring(index, end)))
                    index = end
                }
            }
        }
        pattern.append('$')
        return Regex(pattern.toString())
    }

    private fun closing(phrase: String, open: Int, close: Char): Int {
        val end = phrase.indexOf(close, open)
        require(end != -1) { "Unclosed '${phrase[open]}' in phrase: $phrase" }
        return end
    }

    private fun choice(text: String): String =
        text.split('|').joinToString(separator = "|", prefix = "(?:", postfix = ")") { Regex.escape(it.trim()) }
}
