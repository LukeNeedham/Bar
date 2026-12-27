package com.lukeneedham.bar.voice.taste

import com.lukeneedham.bar.voice.songs.MusicKind
import com.lukeneedham.bar.voice.songs.QueryRespacer
import com.lukeneedham.bar.voice.songs.SongSearch
import com.lukeneedham.bar.voice.spotify.SpotifyWebApi
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CancellationException

/**
 * Searches Spotify and adds the user's own music to what it found, for the bonus of the ranking. The lists come from the store (no
 * network); the only call added to a search is the one that asks which of the found songs are in the user's library, which is skipped when
 * the permission is known to be missing. Whatever goes wrong with the music, the search answer is returned as it is: playing never fails
 * because of it.
 */
class TastedSongSearch(
    private val web: SpotifyWebApi,
    private val api: TasteApi,
    private val taste: TasteSource,
    private val respacer: QueryRespacer,
) {

    /** A known name that the transcript wrote as one word gets its spaces back, which Spotify's search needs. Never fails the search. */
    private suspend fun respaced(query: String): String = try {
        respacer.respace(query, taste.current())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        query
    }

    suspend fun search(query: String, kind: MusicKind = MusicKind.Any): SongSearch {
        val result = web.searchSongs(respaced(query), kind)
        if (result !is SongSearch.Found) return result
        return try {
            val known = taste.current()
            if (known.status != TasteStatus.Ready) return result
            val library = when (val saved = api.savedAmong(result.candidates.filter { !it.isArtist && !it.isAlbum }.map { it.uri })) {
                is TasteCall.Ok -> saved.value
                TasteCall.NeedsLogin -> {
                    taste.markNeedsLogin()
                    return result
                }
                else -> emptySet()
            }
            result.copy(taste = known.copy(libraryUris = library))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("The user's music could not be added to the search", e, tag = "Taste")
            result
        }
    }
}
