package com.lukeneedham.bar.nav

/**
 * A port to Kotlin of `FuzzyScore` from the KISS launcher (https://github.com/Neamar/KISS, `fr.neamar.kiss.utils.fuzzy`),
 * copyright its authors, licensed under the GNU General Public License v3. A Sublime Text inspired fuzzy match; see
 * https://github.com/forrestthewoods/lib_fts/blob/master/docs/fuzzy_match.md. The scoring and the constants are unchanged.
 */
class FuzzyScore(pattern: IntArray) {

    private val patternLength = pattern.size
    private val patternLower = IntArray(patternLength) { Character.toLowerCase(pattern[it]) }

    /** lastStart[p]: last index in the current text where pattern[p..] can still start, -1 if nowhere. */
    private val lastStart = IntArray(patternLength)

    /** The score of [str] for the pattern, or null if [str] does not contain every pattern character in order. Higher is better. */
    fun match(str: IntArray): Int? {
        val recursionLimit = 7 // originally 10

        // Walk backwards to find where each pattern suffix can start at the latest.
        var j = str.size - 1
        for (p in patternLength - 1 downTo 0) {
            while (j >= 0 && Character.toLowerCase(str[j]) != patternLower[p]) j--
            lastStart[p] = j
            if (j >= 0) j--
        }
        // Not a subsequence: no match is possible.
        if (patternLength == 0 || lastStart[0] < 0) return null

        return matchRecursive(str, 0, 0, null, ArrayList(), 0, 0, recursionLimit)
    }

    private fun matchRecursive(
        str: IntArray,
        patternStart: Int,
        strStart: Int,
        srcMatches: List<Int>?,
        matches: MutableList<Int>,
        nextMatchStart: Int,
        recursionCountIn: Int,
        recursionLimit: Int,
    ): Int? {
        var patternCurIndex = patternStart
        var strCurrIndex = strStart
        var nextMatch = nextMatchStart
        val recursionCount = recursionCountIn + 1
        // Return if recursion limit is reached.
        if (recursionCount >= recursionLimit) return null
        // Return if we reached ends of strings.
        if (patternCurIndex == patternLength || strCurrIndex == str.size) return null

        var recursiveMatch = false
        var bestRecursiveMatches: List<Int> = ArrayList()
        var bestRecursiveScore = 0

        var firstMatch = true
        while (patternCurIndex < patternLength && strCurrIndex < str.size) {
            if (patternLower[patternCurIndex] == Character.toLowerCase(str[strCurrIndex])) {
                if (firstMatch && srcMatches != null) {
                    matches.clear()
                    matches.addAll(srcMatches)
                    firstMatch = false
                }

                // Skip recursion when the rest of the pattern can't fit after this position: it would not match.
                if (strCurrIndex + 1 <= lastStart[patternCurIndex]) {
                    val recursiveMatches = ArrayList<Int>()
                    val recursiveScore = matchRecursive(
                        str, patternCurIndex, strCurrIndex + 1, matches, recursiveMatches, nextMatch, recursionCount, recursionLimit,
                    )
                    if (recursiveScore != null) {
                        // Pick best recursive score.
                        if (!recursiveMatch || recursiveScore > bestRecursiveScore) {
                            bestRecursiveMatches = ArrayList(recursiveMatches)
                            bestRecursiveScore = recursiveScore
                        }
                        recursiveMatch = true
                    }
                }

                matches.add(strCurrIndex)
                ++nextMatch
                ++patternCurIndex
            }
            ++strCurrIndex
        }

        var outScore = 0
        val matched = patternCurIndex == patternLength

        if (matched) {
            outScore = 100
            // Apply leading letter penalty
            outScore += maxOf(MAX_LEADING_LETTER_PENALTY, LEADING_LETTER_PENALTY * matches[0])
            // Apply unmatched penalty
            outScore += UNMATCHED_LETTER_PENALTY * (str.size - nextMatch)
            // Apply ordering bonuses
            for (i in matches.indices) {
                val currIdx = matches[i]
                if (i > 0 && currIdx == matches[i - 1] + 1) outScore += ADJACENCY_BONUS
                // Check for bonuses based on neighbor character value.
                if (currIdx > 0) {
                    val neighbor = str[currIdx - 1]
                    val curr = str[currIdx]
                    // Camel case
                    if (neighbor != Character.toUpperCase(neighbor) && curr != Character.toLowerCase(curr)) outScore += CAMEL_BONUS
                    if (Character.isWhitespace(neighbor)) outScore += SEPARATOR_BONUS
                } else {
                    // First letter
                    outScore += FIRST_LETTER_BONUS
                }
            }
        }

        return when {
            // Recursive score is better than "this"
            recursiveMatch && (!matched || bestRecursiveScore > outScore) -> {
                matches.clear()
                matches.addAll(bestRecursiveMatches)
                bestRecursiveScore
            }
            matched -> outScore
            else -> null
        }
    }

    private companion object {
        const val ADJACENCY_BONUS = 20
        const val SEPARATOR_BONUS = 30
        const val CAMEL_BONUS = 30
        const val FIRST_LETTER_BONUS = 30
        const val LEADING_LETTER_PENALTY = -5
        const val MAX_LEADING_LETTER_PENALTY = -45
        const val UNMATCHED_LETTER_PENALTY = -2
    }
}
