package com.lukeneedham.bar.voice.songs

/**
 * Makes the spaces of what was said optional when it is compared with a title or an artist: a transcript may write "BringMeTheHorizon" for
 * "Bring Me the Horizon" (the name is one word officially, Spotify lists it as four), or "black pink" for "Blackpink". A spoken word that is
 * the run of several words of the candidate stuck together is split into them, and several spoken words that are one word of the candidate
 * written apart are joined, so that the words then compare as the same. Everything that is not such a case is left as it was.
 */
class SpaceTolerantWords(private val similarity: (String, String) -> Double) {

    /** [spoken] with the stuck together and the split words made to fit [own]. */
    fun align(spoken: List<String>, own: List<String>): List<String> {
        if (spoken.isEmpty() || own.isEmpty()) return spoken
        val result = mutableListOf<String>()
        var index = 0
        while (index < spoken.size) {
            val word = spoken[index]
            // Already a word of the candidate: nothing to do
            if (own.any { it == word }) {
                result += word
                index++
                continue
            }
            val split = splitInto(word, own)
            if (split != null) {
                result += split
                index++
                continue
            }
            val joined = joinedFrom(spoken, index, own)
            if (joined != null) {
                result += joined.first
                index += joined.second
                continue
            }
            result += word
            index++
        }
        return result
    }

    /** The run of two to [maxRun] consecutive words of [own] that [word] is the same as when stuck together. */
    private fun splitInto(word: String, own: List<String>): List<String>? {
        if (word.length < minJoinedLength) return null
        for (size in maxRun downTo 2) {
            for (start in 0..own.size - size) {
                val run = own.subList(start, start + size)
                if (similarity(word, run.joinToString("")) >= minSimilarity) return run.toList()
            }
        }
        return null
    }

    /** The word of [own] that two to [maxRun] spoken words from [start] make when stuck together, and how many spoken words it took. */
    private fun joinedFrom(spoken: List<String>, start: Int, own: List<String>): Pair<String, Int>? {
        for (size in maxRun downTo 2) {
            if (start + size > spoken.size) continue
            val stuck = spoken.subList(start, start + size).joinToString("")
            if (stuck.length < minJoinedLength) continue
            val target = own.firstOrNull { it.length >= minJoinedLength && similarity(stuck, it) >= minSimilarity }
            if (target != null) return target to size
        }
        return null
    }

    private companion object {
        const val maxRun = 4
        const val minJoinedLength = 5
        const val minSimilarity = 0.85
    }
}
