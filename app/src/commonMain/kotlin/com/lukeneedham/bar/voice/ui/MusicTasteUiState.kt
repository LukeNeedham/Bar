package com.lukeneedham.bar.voice.ui

import com.lukeneedham.bar.voice.taste.TasteStatus

/** What Bar knows about the user's music, as lines of text, and whether a fetch is running. */
data class MusicTasteUiState(
    val status: TasteStatus = TasteStatus.Empty,
    val topArtists: List<String> = emptyList(),
    /** "Title - Artist" for each. */
    val topTracks: List<String> = emptyList(),
    val recentTracks: List<String> = emptyList(),
    /** The names that the speech engine is told to expect, as chosen from the lists. */
    val hints: List<String> = emptyList(),
    /** Whole hours since the lists were fetched; null when they never were. */
    val updatedHoursAgo: Int? = null,
    val isRefreshing: Boolean = false,
)
