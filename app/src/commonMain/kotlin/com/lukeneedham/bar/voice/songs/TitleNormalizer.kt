package com.lukeneedham.bar.voice.songs

/** Turns titles, artist names and transcripts into the same plain lower case words, so that they can be compared. */
class TitleNormalizer {

    /** The words of [text]: lower case, no accents, no punctuation, no "(Remastered 2011)", "feat. ..." or "- Single Version". */
    fun words(text: String): List<String> {
        val cleaned = dropDecorations(text.lowercase())
        val plain = StringBuilder()
        for (char in cleaned) {
            val folded = accents[char]
            when {
                folded != null -> plain.append(folded)
                char == '&' || char == '+' -> plain.append(" and ")
                char == '\'' || char == '\u2019' -> Unit
                char.isLetterOrDigit() -> plain.append(char)
                else -> plain.append(' ')
            }
        }
        return plain.toString().split(' ').filter { it.isNotEmpty() }
    }

    private fun dropDecorations(text: String): String {
        var result = bracketGroup.replace(text) { match -> if (decorationWords.containsMatchIn(match.value)) " " else match.value }
        result = featuring.replace(result, " ")
        val dash = result.indexOf(" - ")
        if (dash >= 0 && decorationWords.containsMatchIn(result.substring(dash))) result = result.substring(0, dash)
        return result
    }

    private companion object {
        val bracketGroup = Regex("""[(\[][^)\]]*[)\]]""")
        val decorationWords = Regex("""remaster|version|mono|stereo|single|deluxe|edit|feat\.?|ft\.?|bonus""")
        val featuring = Regex("""\s(feat\.?|ft\.?|featuring)\s.*$""")

        val accents: Map<Char, String> = buildMap {
            val groups = listOf(
                "a" to "àáâãäåāăą", "c" to "çćčĉċ", "d" to "ďđ", "e" to "èéêëēĕėęě", "g" to "ĝğġģ", "h" to "ĥħ",
                "i" to "ìíîïĩīĭįıİ", "j" to "ĵ", "k" to "ķ", "l" to "ĺļľŀł", "n" to "ñńņňŉ", "o" to "òóôõöøōŏő",
                "r" to "ŕŗř", "s" to "śŝşš", "t" to "ţťŧ", "u" to "ùúûüũūŭůűų", "w" to "ŵ", "y" to "ýÿŷ", "z" to "źżž",
            )
            for ((plain, accented) in groups) accented.forEach { put(it, plain) }
            put('ß', "ss")
            put('æ', "ae")
            put('œ', "oe")
        }
    }
}
