package com.lukeneedham.bar.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.models.ui.ChoiceItem
import com.lukeneedham.bar.voice.models.ui.ModelPageContent
import com.lukeneedham.bar.voice.models.ui.ModelUiState

/** Rendered by CI to docs/screenshots/<position in order.txt>-ModelPage.png: a new language model on an OpenAI account. */
@Preview
@Composable
private fun ModelPageScreenshot() {
    val state = ModelUiState(
        isLoaded = true,
        name = "Chat",
        job = ModelJob.LanguageModel,
        accounts = listOf(ChoiceItem("openai", "OpenAI"), ChoiceItem("groq", "Groq")),
        accountId = "openai",
        defaultModelName = "gpt-4o-mini",
        canSave = true,
    )
    AppTheme {
        ModelPageContent(
            state = state,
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
