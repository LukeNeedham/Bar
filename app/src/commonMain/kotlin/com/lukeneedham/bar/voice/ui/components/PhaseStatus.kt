package com.lukeneedham.bar.voice.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.voice_test_status_listening
import com.lukeneedham.bar.generated.resources.voice_test_status_running
import com.lukeneedham.bar.generated.resources.voice_test_status_speaking
import com.lukeneedham.bar.generated.resources.voice_test_status_working
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.ui.VoiceTestPhase
import org.jetbrains.compose.resources.stringResource

/** Says what the test is doing; draws nothing while it is idle. */
@Composable
internal fun PhaseStatus(phase: VoiceTestPhase, modifier: Modifier = Modifier) {
    when (phase) {
        VoiceTestPhase.Idle -> Unit
        VoiceTestPhase.Listening -> StatusText(stringResource(Res.string.voice_test_status_listening), modifier)
        VoiceTestPhase.Working -> StatusText(stringResource(Res.string.voice_test_status_working), modifier)
        VoiceTestPhase.Running -> StatusText(stringResource(Res.string.voice_test_status_running), modifier)
        VoiceTestPhase.Speaking -> StatusText(stringResource(Res.string.voice_test_status_speaking), modifier)
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { PhaseStatus(phase = VoiceTestPhase.Listening) }
}

@Preview
@Composable
private fun PreviewRunning() {
    AppTheme { PhaseStatus(phase = VoiceTestPhase.Running) }
}

@Preview
@Composable
private fun PreviewSpeaking() {
    AppTheme { PhaseStatus(phase = VoiceTestPhase.Speaking) }
}
