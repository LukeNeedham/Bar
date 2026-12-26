package com.lukeneedham.bar.voice.models.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.models.ui.ModelUiState
import com.lukeneedham.bar.voice.models.ui.SamplePhase

/** What only a voice model has: the voice and the sample to hear it. */
@Composable
internal fun VoiceSection(
    state: ModelUiState,
    onVoiceNameChange: (String) -> Unit,
    onSampleTextChange: (String) -> Unit,
    onSample: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        VoiceNameField(defaultVoiceName = state.defaultVoiceName, value = state.voiceName, onValueChange = onVoiceNameChange)
        SampleSection(
            sampleText = state.sampleText,
            phase = state.samplePhase,
            error = state.sampleError,
            onSampleTextChange = onSampleTextChange,
            onSample = onSample,
        )
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        VoiceSection(
            state = ModelUiState(job = ModelJob.Voice, defaultVoiceName = "coral", sampleText = "Timer set for ten minutes."),
            onVoiceNameChange = {},
            onSampleTextChange = {},
            onSample = {},
        )
    }
}

@Preview
@Composable
private fun PreviewNotAvailable() {
    AppTheme {
        VoiceSection(
            state = ModelUiState(job = ModelJob.Voice, voiceName = "alloy", samplePhase = SamplePhase.NotAvailable),
            onVoiceNameChange = {},
            onSampleTextChange = {},
            onSample = {},
        )
    }
}
