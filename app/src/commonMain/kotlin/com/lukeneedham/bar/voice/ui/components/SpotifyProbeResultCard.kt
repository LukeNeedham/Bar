package com.lukeneedham.bar.voice.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.spotify_probe_connected
import com.lukeneedham.bar.generated.resources.spotify_probe_connected_in
import com.lukeneedham.bar.generated.resources.spotify_probe_connected_ms
import com.lukeneedham.bar.generated.resources.spotify_probe_error_class
import com.lukeneedham.bar.generated.resources.spotify_probe_error_message
import com.lukeneedham.bar.generated.resources.spotify_probe_failed
import com.lukeneedham.bar.generated.resources.spotify_probe_no
import com.lukeneedham.bar.generated.resources.spotify_probe_none
import com.lukeneedham.bar.generated.resources.spotify_probe_on_demand
import com.lukeneedham.bar.generated.resources.spotify_probe_played
import com.lukeneedham.bar.generated.resources.spotify_probe_result_title
import com.lukeneedham.bar.generated.resources.spotify_probe_unknown
import com.lukeneedham.bar.generated.resources.spotify_probe_yes
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.spotify.RemoteResult
import org.jetbrains.compose.resources.stringResource

/** The exact result of the last probe, or that nothing was played yet: the stage, the exception's class and its message for a failure. */
@Composable
internal fun SpotifyProbeResultCard(result: RemoteResult?, modifier: Modifier = Modifier) {
    val rows = when (result) {
        null -> listOf(TestRow(label = null, value = stringResource(Res.string.spotify_probe_none)))
        is RemoteResult.Played -> listOf(
            TestRow(label = null, value = stringResource(Res.string.spotify_probe_played)),
            TestRow(stringResource(Res.string.spotify_probe_connected_in), stringResource(Res.string.spotify_probe_connected_ms, result.connectMillis)),
            TestRow(
                stringResource(Res.string.spotify_probe_on_demand),
                stringResource(
                    when (result.canPlayOnDemand) {
                        true -> Res.string.spotify_probe_yes
                        false -> Res.string.spotify_probe_no
                        null -> Res.string.spotify_probe_unknown
                    },
                ),
            ),
        )
        is RemoteResult.Connected -> listOf(
            TestRow(label = null, value = stringResource(Res.string.spotify_probe_connected)),
            TestRow(stringResource(Res.string.spotify_probe_connected_in), stringResource(Res.string.spotify_probe_connected_ms, result.connectMillis)),
        )
        is RemoteResult.Failed -> listOf(
            TestRow(label = null, value = stringResource(Res.string.spotify_probe_failed, result.stage)),
            TestRow(stringResource(Res.string.spotify_probe_error_class), result.errorClass),
            TestRow(stringResource(Res.string.spotify_probe_error_message), result.message.ifEmpty { "-" }),
        )
    }
    TestSectionCard(title = stringResource(Res.string.spotify_probe_result_title), rows = rows, modifier = modifier)
}

@Preview
@Composable
private fun Preview() {
    AppTheme { SpotifyProbeResultCard(result = null) }
}

@Preview
@Composable
private fun PreviewPlayed() {
    AppTheme { SpotifyProbeResultCard(result = RemoteResult.Played(850, canPlayOnDemand = true)) }
}

@Preview
@Composable
private fun PreviewConnected() {
    AppTheme { SpotifyProbeResultCard(result = RemoteResult.Connected(640)) }
}

@Preview
@Composable
private fun PreviewPlayedUnknown() {
    AppTheme { SpotifyProbeResultCard(result = RemoteResult.Played(2100, canPlayOnDemand = null)) }
}

@Preview
@Composable
private fun PreviewFailed() {
    AppTheme {
        SpotifyProbeResultCard(
            result = RemoteResult.Failed(
                "connect",
                "com.spotify.android.appremote.api.error.UserNotAuthorizedException",
                "Explicit user authorization is required to use Spotify. The user has to complete the auth flow.",
            ),
        )
    }
}
