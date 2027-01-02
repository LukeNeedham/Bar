package com.lukeneedham.bar.voice.songs

import com.lukeneedham.bar.voice.taste.MusicTaste
import com.lukeneedham.bar.voice.taste.TasteStatus

/**
 * Puts the spaces back in a name of the user's own music that the transcript wrote as one word, before the search: Spotify's search finds
 * "Bring Me the Horizon" but hardly "BringMeTheHorizon". Only a word that is exactly a known name of two or more words with its spaces
 * taken out is changed, so a query that does not hold one is returned as it was.
 */
class QueryRespacer(private val normalizer: TitleNormalizer) {

    fun respace(query: String, taste: MusicTaste): String {
        if (taste.status != TasteStatus.Ready) return query
        val known = mutableMapOf<String, String>()
        val names = taste.topArtists + (taste.topTracks + taste.recentTracks).map { it.title }.filter { !it.contains('(') && !it.contains(" - ") }
        for (name in names) {
            val words = normalizer.words(name)
            if (words.size >= 2) known.putIfAbsent(words.joinToString(""), name)
        }
        if (known.isEmpty()) return query
        return query.split(' ').filter { it.isNotEmpty() }.joinToString(" ") { token ->
            val words = normalizer.words(token)
            if (words.size == 1) known[words.first()] ?: token else token
        }
    }
}
