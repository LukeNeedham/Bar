package com.lukeneedham.bar.voice.songs

import com.lukeneedham.bar.voice.taste.MusicTaste
import com.lukeneedham.bar.voice.taste.TasteReason
import kotlin.math.max
import kotlin.math.min

/**
 * Ranks the results of a search by how well the title and the artist explain what was said, so that a "by" is never split by guessing:
 * every candidate is scored on how much of the spoken words its title and artist cover, and how much of its title and artist was said.
 * Words match fuzzily, because a foreign title is often transcribed as an approximation.
 *
 * The user's own music ([MusicTaste]) adds a large bonus (see [SongTasteBonus]) that favours the user's songs and artists, above all for a mis-heard title: it never
 * makes a result confident (that needs the text alone to explain what was said), and a text match ahead by more than the largest bonus still wins.
 */
class SongRanker(
    private val normalizer: TitleNormalizer = TitleNormalizer(),
) {

    private val tasteBonus = SongTasteBonus(normalizer)
    private val spaces = SpaceTolerantWords(::similarity)

    /** A candidate with its text score from 0 to 1, and the [bonus] for being in the user's own music, which is [reason]. */
    data class Scored(
        val candidate: SongCandidate,
        val score: Double,
        val bonus: Double = 0.0,
        val reason: TasteReason? = null,
    ) {
        /** What the order goes by. */
        val total: Double get() = score + bonus
    }

    fun match(spoken: String, candidates: List<SongCandidate>, taste: MusicTaste = MusicTaste()): SongMatch {
        val ranked = rank(spoken, candidates, taste)
        val best = ranked.firstOrNull() ?: return SongMatch.None
        if (best.score < minScore) return SongMatch.None
        val second = ranked.getOrNull(1)
        val isClear = best.score >= confidentScore && (second == null || best.total - second.total >= clearGap)
        return if (isClear) SongMatch.Confident(best.candidate) else SongMatch.Unsure(ranked.take(maxOptions).map { it.candidate })
    }

    /** The candidates, best first, without the repeats of one song (an album, a single and a remaster) that Spotify lists separately. */
    fun rank(spoken: String, candidates: List<SongCandidate>, taste: MusicTaste = MusicTaste()): List<Scored> {
        val spokenWords = normalizer.words(spoken)
        if (spokenWords.isEmpty()) return emptyList()
        val known = tasteBonus.known(taste)
        val seen = mutableSetOf<String>()
        return candidates
            .filter { seen.add(normalizer.words(it.title).joinToString(" ") + "|" + normalizer.words(it.artist).joinToString(" ") + "|" + it.isArtist + "|" + it.isAlbum) }
            .map { candidate ->
                val score = score(spokenWords, candidate)
                // Nothing that the text does not explain at all is helped by being a favourite
                val bonus = if (score >= minScore) tasteBonus.of(candidate, known) else SongTasteBonus.Bonus(0.0, null)
                Scored(candidate, score, bonus.value, bonus.reason)
            }
            // Stable sort: Spotify's own order (by popularity) decides between equal scores, and an artist beats a song of the same score
            .sortedWith(compareByDescending<Scored> { it.total }.thenByDescending { it.candidate.isArtist })
    }

    private fun score(heardWords: List<String>, candidate: SongCandidate): Double {
        val ownWords = if (candidate.isArtist) {
            normalizer.words(candidate.title)
        } else {
            normalizer.words(candidate.title) + normalizer.words(candidate.artist)
        }
        if (ownWords.isEmpty()) return 0.0
        // The spaces are optional: "BringMeTheHorizon" is the same as "Bring Me the Horizon"
        val spokenWords = spaces.align(heardWords, ownWords)
        val available = ownWords.toMutableList()
        var matched = 0.0
        var unmatchedBy = 0
        for (word in spokenWords) {
            var bestIndex = -1
            var bestSimilarity = 0.0
            for ((index, own) in available.withIndex()) {
                val similarity = similarity(word, own)
                if (similarity > bestSimilarity) {
                    bestSimilarity = similarity
                    bestIndex = index
                }
            }
            if (bestIndex >= 0) {
                matched += bestSimilarity
                available.removeAt(bestIndex)
            } else if (word == connector) {
                unmatchedBy++
            }
        }
        // A "by" that joins the title and the artist is in neither of them: it is not held against the candidate
        val spokenCount = spokenWords.size - unmatchedBy
        if (spokenCount <= 0) return 0.0
        val spokenCovered = matched / spokenCount
        val ownCovered = matched / ownWords.size
        return spokenWeight * spokenCovered + ownWeight * ownCovered
    }

    /** 1 for the same word, down to [minWordSimilarity] for a close misspelling, 0 for a different word. */
    private fun similarity(a: String, b: String): Double {
        if (a == b) return 1.0
        val longest = max(a.length, b.length)
        if (min(a.length, b.length) < minFuzzyLength - 1 || longest < minFuzzyLength) return 0.0
        val value = 1.0 - editDistance(a, b).toDouble() / longest
        return if (value >= minWordSimilarity) value else 0.0
    }

    private fun editDistance(a: String, b: String): Int {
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
        const val connector = "by"
        const val spokenWeight = 0.6
        const val ownWeight = 0.4
        const val minFuzzyLength = 4
        const val minWordSimilarity = 0.7

        /** Below this nothing explains what was said. */
        const val minScore = 0.3

        /** From this the best candidate is played without asking, when it is also ahead of the next by [clearGap]. */
        const val confidentScore = 0.85
        const val clearGap = 0.03
        const val maxOptions = 2
    }
}
