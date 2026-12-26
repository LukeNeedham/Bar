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
import com.lukeneedham.bar.voice.models.ui.JobOption
import com.lukeneedham.bar.voice.models.ui.ModelStatus
import com.lukeneedham.bar.voice.models.ui.ModelsPageContent
import com.lukeneedham.bar.voice.models.ui.ModelsUiState

/** Rendered by CI to docs/screenshots/<position in order.txt>-ModelsPage.png: an OpenAI account and a Groq account with no key yet, and what each use case can use. */
@Preview
@Composable
private fun ModelsPageScreenshot() {
    val state = ModelsUiState(
        accounts = listOf(
            AccountItem("openai", "OpenAI", ProviderKind.OpenAi, AccountStatus.Ready, modelCount = 2, isBuiltIn = false),
            AccountItem("groq", "Groq", ProviderKind.Groq, AccountStatus.KeyMissing, modelCount = 0, isBuiltIn = false),
        ),
        jobs = listOf(
            JobChoice(
                ModelJob.SpeechToText,
                listOf(
                    JobOption("device", "On-device recognizer", "builtin", ModelStatus.Ready, isBuiltIn = true, exists = true),
                    JobOption("speech", "OpenAI", "openai", ModelStatus.Ready, isBuiltIn = false, exists = true),
                    JobOption("auto-groq", "Groq", "groq", ModelStatus.KeyMissing, isBuiltIn = false, exists = false),
                ),
                "speech",
            ),
            JobChoice(
                ModelJob.LanguageModel,
                listOf(JobOption("chat", "OpenAI", "openai", ModelStatus.Ready, isBuiltIn = false, exists = true), JobOption("auto-groq-chat", "Groq", "groq", ModelStatus.KeyMissing, isBuiltIn = false, exists = false)),
                "chat",
            ),
            JobChoice(
                ModelJob.Voice,
                listOf(
                    JobOption("builtin", "On-device voice", "builtin", ModelStatus.Ready, isBuiltIn = true, exists = true),
                    JobOption("auto-openai-voice", "OpenAI", "openai", ModelStatus.Ready, isBuiltIn = false, exists = false),
                ),
                "builtin",
            ),
        ),
        speechModels = listOf(ChoiceItem("device", "On-device recognizer"), ChoiceItem("speech", "OpenAI")),
    )
    AppTheme {
        ModelsPageContent(
            state = state,
            onBack = {},
            onAddAccount = {},
            onEditAccount = {},
            onOpenSettings = {},
            onSetActive = { _, _ -> },
            onSetDictation = {},
        )
    }
}
