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
import com.lukeneedham.bar.generated.resources.settings_spotify_title
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.spotify.RemoteResult
import com.lukeneedham.bar.voice.ui.components.PageTitleBar
import com.lukeneedham.bar.voice.ui.components.SpotifyAccountSection
import com.lukeneedham.bar.voice.ui.components.SpotifyAllowSection
import com.lukeneedham.bar.voice.ui.components.SpotifyMusicSection
import com.lukeneedham.bar.voice.taste.TasteStatus
import org.jetbrains.compose.resources.stringResource

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun SpotifySettingsPageContent(
    state: SpotifySettingsUiState,
    onClientIdChange: (String) -> Unit,
    onConnect: () -> Unit,
    onAllowNow: () -> Unit,
    onAllowLater: () -> Unit,
    onOpenMusic: () -> Unit,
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
        PageTitleBar(title = stringResource(Res.string.settings_spotify_title), onBack = onBack)
        SpotifyAccountSection(clientId = state.clientId, isConnected = state.isConnected, onClientIdChange = onClientIdChange, onConnect = onConnect)
        if (state.isConnected) SpotifyMusicSection(status = state.music, onLogInAgain = onConnect, onOpenMusic = onOpenMusic)
        SpotifyAllowSection(state = state.remote, onAllowNow = onAllowNow, onAllowLater = onAllowLater)
    }
}

/** For Android Studio while building the page: nothing set up yet. */
@Preview
@Composable
private fun Preview() {
    AppTheme {
        SpotifySettingsPageContent(state = SpotifySettingsUiState(), onClientIdChange = {}, onConnect = {}, onAllowNow = {}, onAllowLater = {}, onOpenMusic = {}, onBack = {})
    }
}

/** Logged in before Bar asked to read the user's music: the permissions are missing. */
@Preview
@Composable
private fun PreviewMusicNeedsLogin() {
    AppTheme {
        SpotifySettingsPageContent(
            state = SpotifySettingsUiState(clientId = "0bfbf60776414d39b0d95247d2c5dd10", isConnected = true, music = TasteStatus.NeedsLogin),
            onClientIdChange = {},
            onConnect = {},
            onAllowNow = {},
            onAllowLater = {},
            onOpenMusic = {},
            onBack = {},
        )
    }
}

/** Everything set up. */
@Preview
@Composable
private fun PreviewDone() {
    AppTheme {
        SpotifySettingsPageContent(
            state = SpotifySettingsUiState(clientId = "0bfbf60776414d39b0d95247d2c5dd10", isConnected = true, music = TasteStatus.Ready, remote = SpotifyProbeUiState(result = RemoteResult.Connected(640))),
            onClientIdChange = {},
            onConnect = {},
            onAllowNow = {},
            onAllowLater = {},
            onOpenMusic = {},
            onBack = {},
        )
    }
}
