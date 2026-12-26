package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.spotify_allow_help
import com.lukeneedham.bar.generated.resources.spotify_allow_later
import com.lukeneedham.bar.generated.resources.spotify_allow_now
import com.lukeneedham.bar.generated.resources.spotify_allow_title
import com.lukeneedham.bar.generated.resources.spotify_probe_playing
import com.lukeneedham.bar.generated.resources.spotify_probe_waiting
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.spotify.RemoteResult
import com.lukeneedham.bar.voice.ui.SpotifyProbePhase
import com.lukeneedham.bar.voice.ui.SpotifyProbeUiState
import org.jetbrains.compose.resources.stringResource

/**
 * Lets Spotify ask once whether Bar may control it (the Spotify App Remote, which plays every song). The Spotify app has to be in front when it
 * asks, so there is a button that connects after a countdown, to open Spotify first.
 */
@Composable
internal fun SpotifyAllowSection(
    state: SpotifyProbeUiState,
    onAllowNow: () -> Unit,
    onAllowLater: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeading(stringResource(Res.string.spotify_allow_title))
        HintText(stringResource(Res.string.spotify_allow_help))
        AppButton(text = stringResource(Res.string.spotify_allow_now), onClick = onAllowNow)
        AppButton(text = stringResource(Res.string.spotify_allow_later), onClick = onAllowLater)
        when (state.phase) {
            SpotifyProbePhase.Idle -> Unit
            SpotifyProbePhase.Waiting -> StatusText(stringResource(Res.string.spotify_probe_waiting, state.secondsLeft))
            SpotifyProbePhase.Playing -> StatusText(stringResource(Res.string.spotify_probe_playing))
        }
        if (state.result != null) SpotifyProbeResultCard(result = state.result)
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { SpotifyAllowSection(state = SpotifyProbeUiState(), onAllowNow = {}, onAllowLater = {}) }
}

@Preview
@Composable
private fun PreviewWaiting() {
    AppTheme { SpotifyAllowSection(state = SpotifyProbeUiState(SpotifyProbePhase.Waiting, secondsLeft = 6), onAllowNow = {}, onAllowLater = {}) }
}

@Preview
@Composable
private fun PreviewAllowed() {
    AppTheme { SpotifyAllowSection(state = SpotifyProbeUiState(result = RemoteResult.Connected(640)), onAllowNow = {}, onAllowLater = {}) }
}

@Preview
@Composable
private fun PreviewNotAllowed() {
    AppTheme {
        SpotifyAllowSection(
            state = SpotifyProbeUiState(
                result = RemoteResult.Failed("connect", "com.spotify.android.appremote.api.error.UserNotAuthorizedException", "Explicit user authorization is required"),
            ),
            onAllowNow = {},
            onAllowLater = {},
        )
    }
}
