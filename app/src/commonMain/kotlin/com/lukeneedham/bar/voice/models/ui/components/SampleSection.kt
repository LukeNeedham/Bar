package com.lukeneedham.bar.voice.models.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.model_sample_play
import com.lukeneedham.bar.generated.resources.model_sample_stop
import com.lukeneedham.bar.generated.resources.model_sample_text
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ui.SamplePhase
import com.lukeneedham.bar.voice.ui.components.AppButton
import com.lukeneedham.bar.voice.ui.components.AppTextField
import org.jetbrains.compose.resources.stringResource

/** Hearing a voice: the text, the presets that fill it, the play (or stop) button and what came of it. */
@Composable
internal fun SampleSection(
    sampleText: String,
    phase: SamplePhase,
    error: String,
    onSampleTextChange: (String) -> Unit,
    onSample: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AppTextField(
            label = stringResource(Res.string.model_sample_text),
            value = sampleText,
            onValueChange = onSampleTextChange,
        )
        SamplePresetButtons(onPick = onSampleTextChange)
        AppButton(
            text = stringResource(if (phase == SamplePhase.Playing) Res.string.model_sample_stop else Res.string.model_sample_play),
            onClick = onSample,
        )
        SampleMessage(phase = phase, error = error)
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        SampleSection(sampleText = "", phase = SamplePhase.Idle, error = "", onSampleTextChange = {}, onSample = {})
    }
}

@Preview
@Composable
private fun PreviewPlaying() {
    AppTheme {
        SampleSection(sampleText = "Timer set for ten minutes.", phase = SamplePhase.Playing, error = "", onSampleTextChange = {}, onSample = {})
    }
}

@Preview
@Composable
private fun PreviewFailed() {
    AppTheme {
        SampleSection(sampleText = "Timer set for ten minutes.", phase = SamplePhase.Failed, error = "HTTP 401", onSampleTextChange = {}, onSample = {})
    }
}
