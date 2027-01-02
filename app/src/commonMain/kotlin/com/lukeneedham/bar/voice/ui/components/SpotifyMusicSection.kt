package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.settings_spotify_music_help
import com.lukeneedham.bar.generated.resources.settings_spotify_music_login_again
import com.lukeneedham.bar.generated.resources.settings_spotify_music_needs_login
import com.lukeneedham.bar.generated.resources.settings_spotify_music_ready
import com.lukeneedham.bar.generated.resources.settings_spotify_music_show
import com.lukeneedham.bar.generated.resources.settings_spotify_music_title
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.taste.TasteStatus
import org.jetbrains.compose.resources.stringResource

/**
 * Says why Bar asks for the extra Spotify permissions (the user's own music, for the hints and the ranking) and, when the login on the phone
 * lacks them, asks to log in again. Playing works either way.
 */
@Composable
internal fun SpotifyMusicSection(status: TasteStatus, onLogInAgain: () -> Unit, onOpenMusic: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading(stringResource(Res.string.settings_spotify_music_title))
        HintText(stringResource(Res.string.settings_spotify_music_help))
        when (status) {
            TasteStatus.Ready -> {
                StatusText(stringResource(Res.string.settings_spotify_music_ready))
                AppButton(text = stringResource(Res.string.settings_spotify_music_show), onClick = onOpenMusic)
            }
            TasteStatus.NeedsLogin -> {
                HintText(stringResource(Res.string.settings_spotify_music_needs_login))
                AppButton(text = stringResource(Res.string.settings_spotify_music_login_again), onClick = onLogInAgain)
            }
            TasteStatus.Empty -> Unit
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { SpotifyMusicSection(status = TasteStatus.Empty, onLogInAgain = {}, onOpenMusic = {}) }
}

@Preview
@Composable
private fun PreviewReady() {
    AppTheme { SpotifyMusicSection(status = TasteStatus.Ready, onLogInAgain = {}, onOpenMusic = {}) }
}

@Preview
@Composable
private fun PreviewNeedsLogin() {
    AppTheme { SpotifyMusicSection(status = TasteStatus.NeedsLogin, onLogInAgain = {}, onOpenMusic = {}) }
}
