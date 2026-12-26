package com.lukeneedham.bar.voice.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_mic_start
import com.lukeneedham.bar.generated.resources.voice_test_mic_stop
import com.lukeneedham.bar.generated.resources.voice_test_run_stop
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.ui.VoiceTestPhase
import org.jetbrains.compose.resources.stringResource

/** Starts a listening, stops it, or stops what runs after it, by where the test [phase] is. */
@Composable
internal fun MicButton(phase: VoiceTestPhase, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AppButton(
        text = stringResource(
            when (phase) {
                VoiceTestPhase.Listening -> Res.string.voice_test_mic_stop
                VoiceTestPhase.Running, VoiceTestPhase.Speaking -> Res.string.voice_test_run_stop
                else -> Res.string.voice_test_mic_start
            },
        ),
        onClick = onClick,
        modifier = modifier,
    )
}

@Preview
@Composable
private fun Preview() {
    AppTheme { MicButton(phase = VoiceTestPhase.Idle, onClick = {}) }
}

@Preview
@Composable
private fun PreviewListening() {
    AppTheme { MicButton(phase = VoiceTestPhase.Listening, onClick = {}) }
}

@Preview
@Composable
private fun PreviewRunning() {
    AppTheme { MicButton(phase = VoiceTestPhase.Running, onClick = {}) }
}
