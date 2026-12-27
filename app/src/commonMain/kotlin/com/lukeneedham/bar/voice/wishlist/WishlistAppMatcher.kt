package com.lukeneedham.bar.voice.wishlist

/**
 * Finds the app that the first words of [spoken] name. Spaces, case and punctuation do not count ("Lyric Tutor" is "LyricTutor"), a close
 * misspelling is fine, and what follows the name is handed back as the rest. When the words fit more than one app about as well, or none
 * well enough, it says so instead of guessing.
 */
class WishlistAppMatcher {

    fun match(spoken: String, apps: List<WishlistApp>): WishlistMatch {
        val words = spoken.lowercase().replace(punctuation, " ").split(' ').filter { it.isNotEmpty() }
        if (words.isEmpty() || apps.isEmpty()) return WishlistMatch.None

        // The name may be one word or several, and the item may follow it: try each length of the start, the best fit wins
        var best: Scored? = null
        val longest = minOf(words.size, maxNameWords)
        for (count in 1..longest) {
            val name = words.take(count).joinToString("")
            val scores = apps.map { it to similarity(name, normalize(it.name)) }.sortedByDescending { it.second }
            val candidate = Scored(count, scores)
            if (best == null || candidate.top > best.top + epsilon) best = candidate
        }
        val chosen = best ?: return WishlistMatch.None
        val top = chosen.scores.first()
        val runnerUp = chosen.scores.getOrNull(1)?.second ?: 0.0
        return when {
            top.second >= confident && top.second - runnerUp >= clearLead ->
                WishlistMatch.Found(top.first, words.drop(chosen.count).joinToString(" "))
            top.second >= possible ->
                WishlistMatch.Unclear(chosen.scores.filter { it.second >= possible }.take(maxOptions).map { it.first })
            else -> WishlistMatch.None
        }
    }

    private class Scored(val count: Int, val scores: List<Pair<WishlistApp, Double>>) {
        val top: Double get() = scores.first().second
    }

    private fun normalize(text: String): String = text.lowercase().filter { it.isLetterOrDigit() }

    /** From 0 to 1: 1 for the same letters, less for a close misspelling, a middling value when one is part of the other. */
    private fun similarity(a: String, b: String): Double {
        if (a.isEmpty() || b.isEmpty()) return 0.0
        if (a == b) return 1.0
        val longest = maxOf(a.length, b.length)
        val byDistance = 1.0 - distance(a, b).toDouble() / longest
        val isPart = minOf(a.length, b.length) >= minPartLength && (b.contains(a) || a.contains(b))
        return maxOf(byDistance, if (isPart) partScore else 0.0)
    }

    private fun distance(a: String, b: String): Int {
        var previous = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val current = IntArray(b.length + 1)
            current[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                current[j] = minOf(previous[j] + 1, current[j - 1] + 1, previous[j - 1] + cost)
            }
            previous = current
        }
        return previous[b.length]
    }

    private companion object {
        val punctuation = Regex("[^a-z0-9 ]")
        const val maxNameWords = 4
        const val maxOptions = 3
        const val confident = 0.8
        const val clearLead = 0.1
        const val possible = 0.5
        const val partScore = 0.7
        const val minPartLength = 3
        const val epsilon = 0.0001
    }
}
