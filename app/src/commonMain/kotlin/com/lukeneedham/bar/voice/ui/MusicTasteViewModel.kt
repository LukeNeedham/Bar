package com.lukeneedham.bar.voice.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.bar.voice.taste.MusicTaste
import com.lukeneedham.bar.voice.taste.TasteHintChooser
import com.lukeneedham.bar.voice.taste.TasteSource
import com.lukeneedham.bar.voice.taste.TasteTrack
import com.lukeneedham.common.logger.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/** Shows the music that Bar has kept (read only), and fetches it again on request. */
class MusicTasteViewModel(
    private val taste: TasteSource,
    private val hintChooser: TasteHintChooser,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MusicTasteUiState())
    val uiState: StateFlow<MusicTasteUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    /** Fetches the lists again now. */
    fun onRefresh() {
        if (_uiState.value.isRefreshing) return
        _uiState.update { it.copy(isRefreshing = true) }
        viewModelScope.launch {
            try {
                taste.refresh()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("Could not fetch the user's music", e, tag = "Taste")
            }
            load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            val kept = taste.current()
            _uiState.value = kept.toUiState()
        }
    }

    @OptIn(ExperimentalTime::class)
    private fun MusicTaste.toUiState() = MusicTasteUiState(
        status = status,
        topArtists = topArtists,
        topTracks = topTracks.map { it.line() },
        recentTracks = recentTracks.map { it.line() },
        hints = hintChooser.choose(this),
        updatedHoursAgo = if (fetchedAtMs > 0) ((Clock.System.now().toEpochMilliseconds() - fetchedAtMs) / msPerHour).toInt().coerceAtLeast(0) else null,
    )

    private fun TasteTrack.line() = if (artist.isBlank()) title else "$title - $artist"

    private companion object {
        const val msPerHour = 60L * 60 * 1000
    }
}
