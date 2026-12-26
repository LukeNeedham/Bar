package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.settings_spotify_client_id
import com.lukeneedham.bar.generated.resources.settings_spotify_connect
import com.lukeneedham.bar.generated.resources.settings_spotify_connected
import com.lukeneedham.bar.generated.resources.settings_spotify_help
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** The client ID of the user's own Spotify app and the sign in that Bar searches with (the Web API). */
@Composable
internal fun SpotifyAccountSection(
    clientId: String,
    isConnected: Boolean,
    onClientIdChange: (String) -> Unit,
    onConnect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        HintText(stringResource(Res.string.settings_spotify_help))
        AppTextField(label = stringResource(Res.string.settings_spotify_client_id), value = clientId, onValueChange = onClientIdChange)
        if (isConnected) StatusText(stringResource(Res.string.settings_spotify_connected))
        AppButton(text = stringResource(Res.string.settings_spotify_connect), onClick = onConnect)
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { SpotifyAccountSection(clientId = "", isConnected = false, onClientIdChange = {}, onConnect = {}) }
}

@Preview
@Composable
private fun PreviewConnected() {
    AppTheme { SpotifyAccountSection(clientId = "0bfbf60776414d39b0d95247d2c5dd10", isConnected = true, onClientIdChange = {}, onConnect = {}) }
}
