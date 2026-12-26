package com.lukeneedham.bar.voice.models.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.model_save
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.models.ui.components.ModelNameField
import com.lukeneedham.bar.voice.models.ui.components.VoiceSection
import com.lukeneedham.bar.voice.ui.components.AppButton
import com.lukeneedham.bar.voice.ui.components.PageTitleBar
import org.jetbrains.compose.resources.stringResource

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun ModelPageContent(
    state: ModelUiState,
    onBack: () -> Unit,
    onModelNameChange: (String) -> Unit,
    onVoiceNameChange: (String) -> Unit,
    onSampleTextChange: (String) -> Unit,
    onSample: () -> Unit,
    onSave: () -> Unit,
) {
    val theme = AppTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.colors.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        PageTitleBar(title = state.title, onBack = onBack)
        ModelNameField(defaultModelName = state.defaultModelName, value = state.modelName, onValueChange = onModelNameChange)
        if (state.job == ModelJob.Voice) {
            VoiceSection(state = state, onVoiceNameChange = onVoiceNameChange, onSampleTextChange = onSampleTextChange, onSample = onSample)
        }
        AppButton(text = stringResource(Res.string.model_save), onClick = onSave)
    }
}

/** The settings of a speech model. */
@Preview
@Composable
private fun Preview() {
    AppTheme {
        ModelPageContent(
            state = ModelUiState(isLoaded = true, title = "OpenAI", job = ModelJob.SpeechToText, defaultModelName = "gpt-4o-transcribe"),
            onBack = {},
            onModelNameChange = {},
            onVoiceNameChange = {},
            onSampleTextChange = {},
            onSample = {},
            onSave = {},
        )
    }
}

/** A voice model, whose sample failed. */
@Preview
@Composable
private fun PreviewVoice() {
    AppTheme {
        ModelPageContent(
            state = ModelUiState(
                isLoaded = true,
                title = "OpenAI",
                job = ModelJob.Voice,
                defaultModelName = "gpt-4o-mini-tts",
                defaultVoiceName = "coral",
                sampleText = "Timer set for ten minutes.",
                samplePhase = SamplePhase.Failed,
                sampleError = "HTTP 401",
            ),
            onBack = {},
            onModelNameChange = {},
            onVoiceNameChange = {},
            onSampleTextChange = {},
            onSample = {},
            onSave = {},
        )
    }
}
