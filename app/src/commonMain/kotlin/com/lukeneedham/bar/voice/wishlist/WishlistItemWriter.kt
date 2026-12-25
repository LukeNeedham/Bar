package com.lukeneedham.bar.voice.wishlist

import com.lukeneedham.bar.voice.llm.LlmClient

/**
 * Turns what the user dictated into a wishlist item: the language model gives it a short title and a clean Markdown text. It may
 * tidy and structure the words but not add to them; with no model, no signal or an answer that makes no sense, the words themselves
 * are the item, so nothing that was said is lost.
 */
class WishlistItemWriter(private val llm: LlmClient) {

    suspend fun write(dictation: String): WishlistItem {
        val words = dictation.trim()
        val answer = llm.complete(prompt, words)
        return answer?.let { parse(it) } ?: plain(words)
    }

    private fun parse(answer: String): WishlistItem? {
        val lines = answer.trim().lines()
        val first = lines.indexOfFirst { it.isNotBlank() }
        if (first == -1) return null
        val title = lines[first].trim().trimStart('#').trim().trim('"', '*').trim().removePrefix("Title:").trim().trim('"', '*').trim()
        val text = lines.drop(first + 1).joinToString("\n").trim()
        if (title.isEmpty() || text.isEmpty()) return null
        return WishlistItem(title.take(maxTitleLength).trim(), text)
    }

    private fun plain(words: String): WishlistItem {
        val title = words.split(' ', '\n').filter { it.isNotBlank() }.take(plainTitleWords).joinToString(" ").trim('.', ',', '!', '?', ' ')
        return WishlistItem(title.ifEmpty { fallbackTitle }, words)
    }

    companion object {
        const val maxTitleLength = 80
        const val plainTitleWords = 6
        const val fallbackTitle = "Wishlist item"

        const val prompt = "The text is what a user dictated, by speech to text, as a wanted feature or change for one of their apps, " +
            "so a word may be wrong. Write the wishlist item. Answer with a short title of at most eight words on the first line, " +
            "an empty line, and then the item as clean Markdown: what is wanted, in a sentence or a short list, in the words and the " +
            "meaning of the user. Keep every detail, do not add features, reasons or ideas of your own, and do not answer or ask anything. " +
            "No other text, no quotes around the title, no heading marks."
    }
}
