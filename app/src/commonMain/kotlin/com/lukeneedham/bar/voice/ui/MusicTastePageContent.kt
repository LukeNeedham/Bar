package com.lukeneedham.bar.voice.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.music_taste_empty
import com.lukeneedham.bar.generated.resources.music_taste_hints
import com.lukeneedham.bar.generated.resources.music_taste_needs_login
import com.lukeneedham.bar.generated.resources.music_taste_recent
import com.lukeneedham.bar.generated.resources.music_taste_refresh
import com.lukeneedham.bar.generated.resources.music_taste_refreshing
import com.lukeneedham.bar.generated.resources.music_taste_title
import com.lukeneedham.bar.generated.resources.music_taste_top_artists
import com.lukeneedham.bar.generated.resources.music_taste_top_tracks
import com.lukeneedham.bar.generated.resources.music_taste_updated
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.taste.TasteStatus
import com.lukeneedham.bar.voice.ui.components.AppButton
import com.lukeneedham.bar.voice.ui.components.HintText
import com.lukeneedham.bar.voice.ui.components.MusicListCard
import com.lukeneedham.bar.voice.ui.components.PageTitleBar
import org.jetbrains.compose.resources.stringResource

/** All of the page's UI: the music that Bar has kept, read only. `internal`: the screenshots of the app use it too. */
@Composable
internal fun MusicTastePageContent(
    state: MusicTasteUiState,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
) {
    val theme = AppTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.colors.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        PageTitleBar(title = stringResource(Res.string.music_taste_title), onBack = onBack)
        when (state.status) {
            TasteStatus.Empty -> HintText(stringResource(Res.string.music_taste_empty))
            TasteStatus.NeedsLogin -> HintText(stringResource(Res.string.music_taste_needs_login))
            TasteStatus.Ready -> Unit
        }
        state.updatedHoursAgo?.let { HintText(stringResource(Res.string.music_taste_updated, it)) }
        if (state.status != TasteStatus.Empty || state.topArtists.isNotEmpty()) {
            MusicListCard(title = stringResource(Res.string.music_taste_top_artists), lines = state.topArtists)
            MusicListCard(title = stringResource(Res.string.music_taste_top_tracks), lines = state.topTracks)
            MusicListCard(title = stringResource(Res.string.music_taste_recent), lines = state.recentTracks)
            MusicListCard(title = stringResource(Res.string.music_taste_hints), lines = state.hints)
        }
        AppButton(
            text = stringResource(if (state.isRefreshing) Res.string.music_taste_refreshing else Res.string.music_taste_refresh),
            onClick = onRefresh,
        )
    }
}

private val sample = MusicTasteUiState(
    status = TasteStatus.Ready,
    topArtists = listOf("Romeo Santos", "Rosalía", "Marco Borsato"),
    topTracks = listOf("Odio - Romeo Santos, Drake", "Despechá - Rosalía"),
    recentTracks = listOf("Dog Days Are Over - Florence + The Machine", "Dos Días - Marco Borsato"),
    hints = listOf("Romeo Santos", "Dog Days Are Over", "Odio", "Rosalía"),
    updatedHoursAgo = 3,
)

@Preview
@Composable
private fun Preview() {
    AppTheme { MusicTastePageContent(state = sample, onRefresh = {}, onBack = {}) }
}

@Preview
@Composable
private fun PreviewNothingYet() {
    AppTheme { MusicTastePageContent(state = MusicTasteUiState(), onRefresh = {}, onBack = {}) }
}

@Preview
@Composable
private fun PreviewNeedsLogin() {
    AppTheme {
        MusicTastePageContent(state = sample.copy(status = TasteStatus.NeedsLogin, hints = emptyList()), onRefresh = {}, onBack = {})
    }
}

@Preview
@Composable
private fun PreviewRefreshing() {
    AppTheme { MusicTastePageContent(state = sample.copy(isRefreshing = true), onRefresh = {}, onBack = {}) }
}
