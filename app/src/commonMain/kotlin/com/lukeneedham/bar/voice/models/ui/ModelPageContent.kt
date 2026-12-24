package com.lukeneedham.bar.voice.models.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.model_model_name
import com.lukeneedham.bar.generated.resources.model_model_name_default
import com.lukeneedham.bar.generated.resources.model_sample_failed
import com.lukeneedham.bar.generated.resources.model_sample_not_available
import com.lukeneedham.bar.generated.resources.model_sample_play
import com.lukeneedham.bar.generated.resources.model_sample_presets
import com.lukeneedham.bar.generated.resources.model_sample_playing
import com.lukeneedham.bar.generated.resources.model_sample_stop
import com.lukeneedham.bar.generated.resources.model_sample_text
import com.lukeneedham.bar.generated.resources.model_save
import com.lukeneedham.bar.generated.resources.model_voice_name
import com.lukeneedham.bar.generated.resources.model_voice_name_default
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.ui.components.AppButton
import com.lukeneedham.bar.voice.ui.components.AppTextField
import com.lukeneedham.bar.voice.ui.components.BackIconButton
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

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
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            BackIconButton(onClick = onBack)
            BasicText(
                text = state.title,
                style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold),
            )
        }
        AppTextField(
            label = if (state.defaultModelName.isEmpty()) {
                stringResource(Res.string.model_model_name)
            } else {
                stringResource(Res.string.model_model_name_default, state.defaultModelName)
            },
            value = state.modelName,
            onValueChange = onModelNameChange,
        )
        if (state.job == ModelJob.Voice) {
            AppTextField(
                label = if (state.defaultVoiceName.isEmpty()) {
                    stringResource(Res.string.model_voice_name)
                } else {
                    stringResource(Res.string.model_voice_name_default, state.defaultVoiceName)
                },
                value = state.voiceName,
                onValueChange = onVoiceNameChange,
            )
            AppTextField(
                label = stringResource(Res.string.model_sample_text),
                value = state.sampleText,
                onValueChange = onSampleTextChange,
            )
            BasicText(
                text = stringResource(Res.string.model_sample_presets),
                style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 14.sp, lineHeight = 20.sp),
            )
            SamplePreset.entries.forEach { preset ->
                val text = stringResource(preset.text)
                AppButton(text = stringResource(preset.label), onClick = { onSampleTextChange(text) })
            }
            AppButton(
                text = stringResource(if (state.samplePhase == SamplePhase.Playing) Res.string.model_sample_stop else Res.string.model_sample_play),
                onClick = onSample,
            )
            sampleMessage(state)?.let { message ->
                BasicText(
                    text = message,
                    style = TextStyle(
                        color = if (state.samplePhase == SamplePhase.Failed || state.samplePhase == SamplePhase.NotAvailable) theme.colors.status.failed else theme.colors.text,
                        fontFamily = theme.typefaces.body,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    ),
                )
            }
        }
        AppButton(text = stringResource(Res.string.model_save), onClick = onSave)
    }
}

@Composable
private fun sampleMessage(state: ModelUiState): String? = when (state.samplePhase) {
    SamplePhase.Idle -> null
    SamplePhase.Playing -> stringResource(Res.string.model_sample_playing)
    SamplePhase.Failed -> stringResource(Res.string.model_sample_failed, state.sampleError)
    SamplePhase.NotAvailable -> stringResource(Res.string.model_sample_not_available)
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
