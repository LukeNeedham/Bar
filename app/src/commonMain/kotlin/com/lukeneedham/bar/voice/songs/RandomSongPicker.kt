package com.lukeneedham.bar.voice.songs

import com.lukeneedham.bar.voice.taste.TasteSource
import com.lukeneedham.bar.voice.taste.TasteTrack
import kotlin.random.Random

/**
 * Picks a song for "play anything": at random from what the user played lately, or, when that is not known, from their top songs. Never
 * the song picked last, when there is another. It reads what is kept and never calls the network.
 */
class RandomSongPicker(
    private val taste: TasteSource,
    private val random: Random = Random.Default,
) {
    private var lastUri: String? = null

    /** A song of the user's listening, or null when nothing is known of it (nothing fetched, or the permission is missing). */
    suspend fun pick(): SongCandidate? {
        val kept = taste.current()
        val pool = kept.recentTracks.ifEmpty { kept.topTracks }.filter { it.uri.isNotBlank() }.distinctBy { it.uri }
        if (pool.isEmpty()) return null
        val choices = pool.filter { it.uri != lastUri }.ifEmpty { pool }
        val chosen: TasteTrack = choices[random.nextInt(choices.size)]
        lastUri = chosen.uri
        return SongCandidate(uri = chosen.uri, title = chosen.title, artist = chosen.artist)
    }
}
