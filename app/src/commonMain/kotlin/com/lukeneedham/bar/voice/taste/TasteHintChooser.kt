package com.lukeneedham.bar.voice.taste

/**
 * Chooses the names of the user's music that the speech engine is told to expect: sources in, a short list out. The sources are taken
 * in turn (an artist, a recent song, a top song, then the next of each), so that no source crowds out the others, and each is in order of
 * rank or recency. Accents are kept (they are the point), "(feat. ...)" and "- Remastered" are dropped, and nothing is there twice.
 */
class TasteHintChooser {

    fun choose(taste: MusicTaste, limit: Int = defaultLimit): List<String> {
        if (taste.status != TasteStatus.Ready || limit <= 0) return emptyList()
        val sources = listOf(
            taste.topArtists,
            taste.recentTracks.map { it.title },
            taste.topTracks.map { it.title },
        ).map { names -> names.map { clean(it) }.filter { it.isNotEmpty() && it.length <= maxNameLength } }
        val seen = mutableSetOf<String>()
        val chosen = mutableListOf<String>()
        val longest = sources.maxOf { it.size }
        for (index in 0 until longest) {
            for (source in sources) {
                val name = source.getOrNull(index) ?: continue
                if (chosen.size < limit && seen.add(name.lowercase())) chosen += name
            }
        }
        return chosen
    }

    private fun clean(name: String): String {
        var result = brackets.replace(name, " ")
        val dash = result.indexOf(" - ")
        if (dash >= 0) result = result.substring(0, dash)
        return result.replace(spaces, " ").trim()
    }

    companion object {
        /** Names of the user's music in one hint list: the rest of the 40 words is for the command words and the other names. */
        const val defaultLimit = 12

        /** A name longer than this is a sentence, not something to expect. */
        const val maxNameLength = 40
        private val brackets = Regex("""[(\[][^)\]]*[)\]]""")
        private val spaces = Regex("""\s+""")
    }
}
