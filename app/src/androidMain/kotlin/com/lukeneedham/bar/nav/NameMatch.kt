package com.lukeneedham.bar.nav

/**
 * Scores how well a typed query matches an app name, in the spirit of the KISS launcher's search: the query's letters must
 * appear in the name in order (not necessarily together), and the best way of laying them over the name is scored. Matches
 * that start the name or a word, that start a camelCase hump, or that run together score higher; letters skipped before
 * the first match and letters of the name left over cost points. Both strings are expected to be normalised already.
 */
class NameMatch(query: IntArray) {

    private val query = IntArray(query.size) { Character.toLowerCase(query[it]) }

    /** The score of [name], or null if it does not contain the query's letters in order. Higher is better. */
    fun score(name: IntArray): Int? {
        val m = query.size
        val n = name.size
        if (m == 0 || m > n) return null
        // best[j]: the best score of laying query[0..i] over the name with query[i] on name[j], or none.
        var best = IntArray(n) { none }
        for (j in 0 until n) {
            if (Character.toLowerCase(name[j]) == query[0]) {
                best[j] = bonus(name, j) + maxOf(leadingPenaltyMax, leadingPenalty * j)
            }
        }
        for (i in 1 until m) {
            val next = IntArray(n) { none }
            // The best earlier match that is not directly before j, kept as j advances.
            var bestBefore = none
            for (j in i until n) {
                if (j >= 2 && best[j - 2] > bestBefore) bestBefore = best[j - 2]
                if (Character.toLowerCase(name[j]) != query[i]) continue
                val apart = bestBefore
                val together = if (best[j - 1] == none) none else best[j - 1] + togetherBonus
                val previous = maxOf(apart, together)
                if (previous != none) next[j] = previous + bonus(name, j)
            }
            best = next
        }
        val top = best.max()
        if (top == none) return null
        return base + top + leftoverPenalty * (n - m)
    }

    /** What a match on name[j] is worth for where it sits in the name. */
    private fun bonus(name: IntArray, j: Int): Int {
        if (j == 0) return startBonus
        val before = name[j - 1]
        val here = name[j]
        var bonus = 0
        if (Character.isWhitespace(before)) bonus += wordBonus
        if (Character.isLowerCase(before) && Character.isUpperCase(here)) bonus += humpBonus
        return bonus
    }

    private companion object {
        /** Marks "no way to lay the query this far"; far enough below any real score not to be reached by adding penalties. */
        const val none = Int.MIN_VALUE / 2
        const val base = 100
        const val startBonus = 30
        const val wordBonus = 30
        const val humpBonus = 25
        const val togetherBonus = 20
        const val leadingPenalty = -5
        const val leadingPenaltyMax = -45
        const val leftoverPenalty = -2
    }
}
