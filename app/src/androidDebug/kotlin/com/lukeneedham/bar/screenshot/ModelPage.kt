package com.lukeneedham.bar.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.models.ui.ModelPageContent
import com.lukeneedham.bar.voice.models.ui.ModelUiState

/** Rendered by CI to docs/screenshots/<position in order.txt>-ModelPage.png: the settings of an OpenAI voice, with a sample text. */
@Preview
@Composable
private fun ModelPageScreenshot() {
    val state = ModelUiState(
        isLoaded = true,
        title = "OpenAI",
        job = ModelJob.Voice,
        defaultModelName = "gpt-4o-mini-tts",
        defaultVoiceName = "coral",
        sampleText = "Timer set for ten minutes.",
    )
    AppTheme {
        ModelPageContent(
            state = state,
            onBack = {},
            onModelNameChange = {},
            onVoiceNameChange = {},
            onSampleTextChange = {},
            onSample = {},
            onSave = {},
        )
    }
}
