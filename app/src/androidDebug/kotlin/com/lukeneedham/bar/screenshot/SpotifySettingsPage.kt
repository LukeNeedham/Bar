package com.lukeneedham.bar.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.spotify.RemoteResult
import com.lukeneedham.bar.voice.ui.SpotifyProbeUiState
import com.lukeneedham.bar.voice.ui.SpotifySettingsPageContent
import com.lukeneedham.bar.voice.ui.SpotifySettingsUiState

/** Rendered by CI to docs/screenshots/<position in order.txt>-SpotifySettingsPage.png: the client ID set, the search signed in and Bar allowed in Spotify. */
@Preview
@Composable
private fun SpotifySettingsPageScreenshot() {
    val state = SpotifySettingsUiState(
        clientId = "0bfbf60776414d39b0d95247d2c5dd10",
        isConnected = true,
        remote = SpotifyProbeUiState(result = RemoteResult.Connected(640)),
    )
    AppTheme {
        SpotifySettingsPageContent(state = state, onClientIdChange = {}, onConnect = {}, onAllowNow = {}, onAllowLater = {}, onOpenMusic = {}, onBack = {})
    }
}
