package com.lukeneedham.bar.voice.tts

/** Cuts a spoken answer into pieces, so that the first is fetched and played while the next is fetched. */
object SentenceSplitter {
    /** A piece is closed once it has this many characters, so that the first word comes soon but a request is not a few words. */
    const val minChars = 40

    /** No piece is longer than this (OpenAI takes 4096). */
    const val maxChars = 1000

    private const val sentenceEnds = ".!?…"

    fun split(text: String): List<String> {
        val pieces = mutableListOf<String>()
        var current = StringBuilder()
        for (sentence in sentences(text.trim())) {
            if (current.isNotEmpty()) current.append(' ')
            current.append(sentence)
            if (current.length >= minChars) {
                pieces += current.toString()
                current = StringBuilder()
            }
        }
        if (current.isNotEmpty()) {
            if (pieces.isNotEmpty() && current.length < minChars && pieces.last().length + current.length < maxChars) {
                pieces[pieces.lastIndex] = pieces.last() + " " + current
            } else {
                pieces += current.toString()
            }
        }
        return pieces.flatMap { limit(it) }
    }

    private fun sentences(text: String): List<String> {
        val result = mutableListOf<String>()
        var start = 0
        for (index in text.indices) {
            val endsHere = text[index] in sentenceEnds && (index == text.lastIndex || text[index + 1].isWhitespace())
            if (endsHere) {
                result += text.substring(start, index + 1).trim()
                start = index + 1
            }
        }
        if (start < text.length) result += text.substring(start).trim()
        return result.filter { it.isNotEmpty() }
    }

    private fun limit(piece: String): List<String> {
        if (piece.length <= maxChars) return listOf(piece)
        val cut = piece.lastIndexOf(' ', maxChars).takeIf { it > 0 } ?: maxChars
        return listOf(piece.substring(0, cut).trim()) + limit(piece.substring(cut).trim())
    }
}
