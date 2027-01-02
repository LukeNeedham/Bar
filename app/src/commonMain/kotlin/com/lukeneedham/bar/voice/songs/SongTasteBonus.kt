package com.lukeneedham.bar.voice.songs

import com.lukeneedham.bar.voice.taste.MusicTaste
import com.lukeneedham.bar.voice.taste.TasteReason
import com.lukeneedham.bar.voice.taste.TasteStatus

/**
 * The bonus of a result that is in the user's own music, which is large: a song in the library or played recently counts most, then a top
 * song, then a song of a top artist. Only the largest one counts, and it never exceeds [maxBonus]. A text score ahead by more than that
 * still wins, and a result the text hardly explains (under the ranker's minimum) gets none.
 */
class SongTasteBonus(private val normalizer: TitleNormalizer) {

    /** The bonus (0 when none) and why. */
    data class Bonus(val value: Double, val reason: TasteReason?)

    /** The user's music turned into what [of] compares with, once for all the candidates of a ranking. */
    class Known(taste: MusicTaste, normalizer: TitleNormalizer) {
        val isUsable = taste.status == TasteStatus.Ready || taste.libraryUris.isNotEmpty()
        val artists = if (taste.status == TasteStatus.Ready) taste.topArtists.map { key(normalizer, it) }.toSet() else emptySet()
        val topTracks = if (taste.status == TasteStatus.Ready) taste.topTracks.map { key(normalizer, it.title, it.artist) }.toSet() else emptySet()
        val recent = if (taste.status == TasteStatus.Ready) taste.recentTracks.map { key(normalizer, it.title, it.artist) }.toSet() else emptySet()
        val library = taste.libraryUris

        private fun key(normalizer: TitleNormalizer, name: String) = normalizer.words(name).joinToString(" ")

        private fun key(normalizer: TitleNormalizer, title: String, artist: String) = key(normalizer, title) + "|" + key(normalizer, artist)
    }

    fun known(taste: MusicTaste) = Known(taste, normalizer)

    fun of(candidate: SongCandidate, known: Known): Bonus {
        if (!known.isUsable) return none
        val trackKey = normalizer.words(candidate.title).joinToString(" ") + "|" + normalizer.words(candidate.artist).joinToString(" ")
        val artistNames = if (candidate.isArtist) {
            listOf(normalizer.words(candidate.title).joinToString(" "))
        } else {
            candidate.artist.split(", ").map { normalizer.words(it).joinToString(" ") }
        }
        return when {
            !candidate.isArtist && candidate.uri in known.library -> Bonus(libraryBonus, TasteReason.InLibrary)
            !candidate.isArtist && trackKey in known.recent -> Bonus(recentBonus, TasteReason.PlayedRecently)
            !candidate.isArtist && trackKey in known.topTracks -> Bonus(topTrackBonus, TasteReason.TopTrack)
            artistNames.any { it.isNotEmpty() && it in known.artists } -> Bonus(topArtistBonus, TasteReason.TopArtist)
            else -> none
        }
    }

    companion object {
        const val libraryBonus = 0.30
        const val recentBonus = 0.30
        const val topTrackBonus = 0.25
        const val topArtistBonus = 0.20

        /** The largest bonus there is: a text score ahead by more than this cannot be overtaken. */
        const val maxBonus = libraryBonus
        private val none = Bonus(0.0, null)
    }
}
