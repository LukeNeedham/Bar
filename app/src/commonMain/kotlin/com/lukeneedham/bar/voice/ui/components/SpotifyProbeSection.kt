package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.spotify_probe_help
import com.lukeneedham.bar.generated.resources.spotify_probe_play_later
import com.lukeneedham.bar.generated.resources.spotify_probe_play_now
import com.lukeneedham.bar.generated.resources.spotify_probe_playing
import com.lukeneedham.bar.generated.resources.spotify_probe_title
import com.lukeneedham.bar.generated.resources.spotify_probe_waiting
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.spotify.RemoteResult
import com.lukeneedham.bar.voice.ui.SpotifyProbePhase
import com.lukeneedham.bar.voice.ui.SpotifyProbeUiState
import org.jetbrains.compose.resources.stringResource

/** The probe of Spotify's App Remote: plays a fixed track now, or after a countdown, and shows the exact result. */
@Composable
internal fun SpotifyProbeSection(
    state: SpotifyProbeUiState,
    onPlayNow: () -> Unit,
    onPlayLater: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeading(stringResource(Res.string.spotify_probe_title))
        HintText(stringResource(Res.string.spotify_probe_help))
        AppButton(text = stringResource(Res.string.spotify_probe_play_now), onClick = onPlayNow)
        AppButton(text = stringResource(Res.string.spotify_probe_play_later), onClick = onPlayLater)
        when (state.phase) {
            SpotifyProbePhase.Idle -> Unit
            SpotifyProbePhase.Waiting -> StatusText(stringResource(Res.string.spotify_probe_waiting, state.secondsLeft))
            SpotifyProbePhase.Playing -> StatusText(stringResource(Res.string.spotify_probe_playing))
        }
        SpotifyProbeResultCard(result = state.result)
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { SpotifyProbeSection(state = SpotifyProbeUiState(), onPlayNow = {}, onPlayLater = {}) }
}

@Preview
@Composable
private fun PreviewWaiting() {
    AppTheme {
        SpotifyProbeSection(state = SpotifyProbeUiState(SpotifyProbePhase.Waiting, secondsLeft = 7), onPlayNow = {}, onPlayLater = {})
    }
}

@Preview
@Composable
private fun PreviewPlaying() {
    AppTheme { SpotifyProbeSection(state = SpotifyProbeUiState(SpotifyProbePhase.Playing), onPlayNow = {}, onPlayLater = {}) }
}

@Preview
@Composable
private fun PreviewPlayed() {
    AppTheme {
        SpotifyProbeSection(state = SpotifyProbeUiState(result = RemoteResult.Played(850, canPlayOnDemand = true)), onPlayNow = {}, onPlayLater = {})
    }
}

@Preview
@Composable
private fun PreviewFailed() {
    AppTheme {
        SpotifyProbeSection(
            state = SpotifyProbeUiState(
                result = RemoteResult.Failed("connect", "com.spotify.android.appremote.api.error.CouldNotFindSpotifyApp", "Spotify app could not be found"),
            ),
            onPlayNow = {},
            onPlayLater = {},
        )
    }
}
