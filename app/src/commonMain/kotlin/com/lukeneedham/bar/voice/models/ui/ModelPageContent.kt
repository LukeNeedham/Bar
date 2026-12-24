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
import com.lukeneedham.bar.generated.resources.model_account
import com.lukeneedham.bar.generated.resources.model_add_account
import com.lukeneedham.bar.generated.resources.model_delete
import com.lukeneedham.bar.generated.resources.model_job
import com.lukeneedham.bar.generated.resources.model_model_name
import com.lukeneedham.bar.generated.resources.model_model_name_default
import com.lukeneedham.bar.generated.resources.model_name
import com.lukeneedham.bar.generated.resources.model_no_account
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
import com.lukeneedham.bar.generated.resources.model_title_edit
import com.lukeneedham.bar.generated.resources.model_title_new
import com.lukeneedham.bar.generated.resources.models_job_language
import com.lukeneedham.bar.generated.resources.models_job_speech
import com.lukeneedham.bar.generated.resources.models_job_voice
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.ui.components.AppButton
import com.lukeneedham.bar.voice.ui.components.AppDropdown
import com.lukeneedham.bar.voice.ui.components.AppDropdownOption
import com.lukeneedham.bar.voice.ui.components.AppTextField
import com.lukeneedham.bar.voice.ui.components.BackIconButton
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun ModelPageContent(
    state: ModelUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onJobChange: (ModelJob) -> Unit,
    onAccountChange: (String) -> Unit,
    onModelNameChange: (String) -> Unit,
    onVoiceNameChange: (String) -> Unit,
    onSampleTextChange: (String) -> Unit,
    onSample: () -> Unit,
    onAddAccount: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
) {
    val theme = AppTheme.current
    val jobOptions = state.jobs.map { AppDropdownOption(it.name, jobName(it)) }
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
                text = stringResource(if (state.isNew) Res.string.model_title_new else Res.string.model_title_edit),
                style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold),
            )
        }
        AppTextField(label = stringResource(Res.string.model_name), value = state.name, onValueChange = onNameChange)
        AppDropdown(
            label = stringResource(Res.string.model_job),
            options = jobOptions,
            selectedId = state.job.name,
            onSelect = { name -> state.jobs.firstOrNull { it.name == name }?.let(onJobChange) },
        )
        if (state.accounts.isEmpty()) {
            BasicText(
                text = stringResource(Res.string.model_no_account),
                style = TextStyle(color = theme.colors.status.failed, fontFamily = theme.typefaces.body, fontSize = 14.sp, lineHeight = 20.sp),
            )
            AppButton(text = stringResource(Res.string.model_add_account), onClick = onAddAccount)
        } else {
            AppDropdown(
                label = stringResource(Res.string.model_account),
                options = state.accounts.map { AppDropdownOption(it.id, it.name) },
                selectedId = state.accountId,
                onSelect = onAccountChange,
            )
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
        }
        AppButton(text = stringResource(Res.string.model_save), onClick = onSave)
        if (!state.isNew) AppButton(text = stringResource(Res.string.model_delete), onClick = onDelete)
    }
}

@Composable
private fun sampleMessage(state: ModelUiState): String? = when (state.samplePhase) {
    SamplePhase.Idle -> null
    SamplePhase.Playing -> stringResource(Res.string.model_sample_playing)
    SamplePhase.Failed -> stringResource(Res.string.model_sample_failed, state.sampleError)
    SamplePhase.NotAvailable -> stringResource(Res.string.model_sample_not_available)
}

@Composable
private fun jobName(job: ModelJob): String = stringResource(
    when (job) {
        ModelJob.SpeechToText -> Res.string.models_job_speech
        ModelJob.LanguageModel -> Res.string.models_job_language
        ModelJob.Voice -> Res.string.models_job_voice
    },
)

/** For Android Studio while building the page: a new language model. */
@Preview
@Composable
private fun Preview() {
    AppTheme {
        ModelPageContent(
            state = ModelUiState(
                isLoaded = true,
                name = "Chat",
                job = ModelJob.LanguageModel,
                accounts = listOf(ChoiceItem("a", "OpenAI"), ChoiceItem("b", "Groq")),
                accountId = "a",
                defaultModelName = "gpt-4o-mini",
                canSave = true,
            ),
            onBack = {},
            onNameChange = {},
            onJobChange = {},
            onAccountChange = {},
            onModelNameChange = {},
            onVoiceNameChange = {},
            onSampleTextChange = {},
            onSample = {},
            onAddAccount = {},
            onSave = {},
            onDelete = {},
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
                name = "Natural voice",
                job = ModelJob.Voice,
                accounts = listOf(ChoiceItem("a", "OpenAI"), ChoiceItem("b", "Groq")),
                accountId = "a",
                defaultModelName = "gpt-4o-mini-tts",
                defaultVoiceName = "coral",
                sampleText = "Timer set for ten minutes.",
                samplePhase = SamplePhase.Failed,
                sampleError = "HTTP 401",
                canSave = true,
            ),
            onBack = {},
            onNameChange = {},
            onJobChange = {},
            onAccountChange = {},
            onModelNameChange = {},
            onVoiceNameChange = {},
            onSampleTextChange = {},
            onSample = {},
            onAddAccount = {},
            onSave = {},
            onDelete = {},
        )
    }
}
