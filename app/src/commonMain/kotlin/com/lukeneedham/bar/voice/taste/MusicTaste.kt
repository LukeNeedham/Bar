package com.lukeneedham.bar.voice.taste

import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * What Bar knows about the user's own music, kept between runs. It is only ever used as a tie-break and as a hint for the speech engine, so
 * an empty one (nothing fetched, or the permission missing) just means that Bar works from the text alone.
 */
@Serializable
data class MusicTaste(
    val topArtists: List<String> = emptyList(),
    val topTracks: List<TasteTrack> = emptyList(),
    val recentTracks: List<TasteTrack> = emptyList(),
    val status: TasteStatus = TasteStatus.Empty,
    /** When the lists were fetched, in milliseconds. */
    val fetchedAtMs: Long = 0,
    /** When a fetch was last tried, whatever came of it, so that a failing one is not tried at every listening. */
    val attemptedAtMs: Long = 0,
    /** The tracks of one search that are in the user's library. Never kept: it is found for each search. */
    @Transient val libraryUris: Set<String> = emptySet(),
)
