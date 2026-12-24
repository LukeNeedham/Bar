package com.lukeneedham.bar.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.models.ProviderKind
import com.lukeneedham.bar.voice.models.ui.AccountItem
import com.lukeneedham.bar.voice.models.ui.AccountStatus
import com.lukeneedham.bar.voice.models.ui.ChoiceItem
import com.lukeneedham.bar.voice.models.ui.JobChoice
import com.lukeneedham.bar.voice.models.ui.ModelItem
import com.lukeneedham.bar.voice.models.ui.ModelStatus
import com.lukeneedham.bar.voice.models.ui.ModelsPageContent
import com.lukeneedham.bar.voice.models.ui.ModelsUiState

/** Rendered by CI to docs/screenshots/<position in order.txt>-ModelsPage.png: an OpenAI account for speech and chat, a Groq account with no key yet. */
@Preview
@Composable
private fun ModelsPageScreenshot() {
    val state = ModelsUiState(
        accounts = listOf(
            AccountItem("openai", "OpenAI", ProviderKind.OpenAi, AccountStatus.Ready, modelCount = 2, isBuiltIn = false),
            AccountItem("groq", "Groq", ProviderKind.Groq, AccountStatus.KeyMissing, modelCount = 1, isBuiltIn = false),
            AccountItem("phone", "Phone", ProviderKind.PhoneRecognizer, AccountStatus.Ready, modelCount = 1, isBuiltIn = true),
        ),
        models = listOf(
            ModelItem("speech", "Speech", ModelJob.SpeechToText, "OpenAI", "gpt-4o-transcribe", true, ModelStatus.Ready, isBuiltIn = false),
            ModelItem("fast", "Fast speech", ModelJob.SpeechToText, "Groq", "whisper-large-v3-turbo", false, ModelStatus.KeyMissing, isBuiltIn = false),
            ModelItem("chat", "Chat", ModelJob.LanguageModel, "OpenAI", "gpt-4o-mini", true, ModelStatus.Ready, isBuiltIn = false),
            ModelItem("device", "On-device recognizer", ModelJob.SpeechToText, "Phone", "", false, ModelStatus.Ready, isBuiltIn = true),
        ),
        jobs = listOf(
            JobChoice(ModelJob.SpeechToText, listOf(ChoiceItem("speech", "Speech"), ChoiceItem("fast", "Fast speech"), ChoiceItem("device", "On-device recognizer")), "speech"),
            JobChoice(ModelJob.LanguageModel, listOf(ChoiceItem("chat", "Chat")), "chat"),
            JobChoice(ModelJob.Voice, listOf(ChoiceItem("builtin", "On-device voice"), ChoiceItem("natural", "Natural voice")), "natural"),
        ),
        speechModels = listOf(ChoiceItem("speech", "Speech"), ChoiceItem("fast", "Fast speech"), ChoiceItem("device", "On-device recognizer")),
    )
    AppTheme {
        ModelsPageContent(
            state = state,
            onBack = {},
            onAddAccount = {},
            onEditAccount = {},
            onAddModel = {},
            onEditModel = {},
            onSetActive = {},
            onSetDictation = {},
        )
    }
}
