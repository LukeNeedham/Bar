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
import com.lukeneedham.bar.generated.resources.models_in_use_title
import com.lukeneedham.bar.generated.resources.models_intro
import com.lukeneedham.bar.generated.resources.models_title
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.models.ProviderKind
import com.lukeneedham.bar.voice.models.ui.components.AccountsSection
import com.lukeneedham.bar.voice.models.ui.components.JobsCard
import com.lukeneedham.bar.voice.ui.components.HintText
import com.lukeneedham.bar.voice.ui.components.PageTitleBar
import com.lukeneedham.bar.voice.ui.components.SectionHeading
import org.jetbrains.compose.resources.stringResource

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun ModelsPageContent(
    state: ModelsUiState,
    onBack: () -> Unit,
    onAddAccount: () -> Unit,
    onEditAccount: (String) -> Unit,
    onOpenSettings: (String) -> Unit,
    onSetActive: (ModelJob, String) -> Unit,
    onSetDictation: (String) -> Unit,
) {
    val theme = AppTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.colors.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PageTitleBar(title = stringResource(Res.string.models_title), onBack = onBack)
        HintText(stringResource(Res.string.models_intro))
        AccountsSection(accounts = state.accounts, onAddAccount = onAddAccount, onEditAccount = onEditAccount)
        SectionHeading(stringResource(Res.string.models_in_use_title))
        JobsCard(
            jobs = state.jobs,
            speechModels = state.speechModels,
            dictationModelId = state.dictationModelId,
            onSetActive = onSetActive,
            onOpenSettings = onOpenSettings,
            onSetDictation = onSetDictation,
        )
    }
}

/** For Android Studio while building the page. */
@Preview
@Composable
private fun Preview() {
    AppTheme {
        ModelsPageContent(
            state = ModelsUiState(
                accounts = listOf(
                    AccountItem("a", "OpenAI", ProviderKind.OpenAi, AccountStatus.Ready, 2, isBuiltIn = false),
                    AccountItem("b", "Groq", ProviderKind.Groq, AccountStatus.KeyMissing, 1, isBuiltIn = false),
                ),
                jobs = listOf(
                    JobChoice(
                        ModelJob.SpeechToText,
                        listOf(
                            JobOption("device", "On-device recognizer", "builtin", ModelStatus.Ready, isBuiltIn = true, exists = true),
                            JobOption("m1", "OpenAI", "a", ModelStatus.Ready, isBuiltIn = false, exists = true),
                            JobOption("m2", "Groq", "b", ModelStatus.KeyMissing, isBuiltIn = false, exists = false),
                        ),
                        "m1",
                    ),
                    JobChoice(ModelJob.LanguageModel, listOf(JobOption("m3", "OpenAI", "a", ModelStatus.Ready, isBuiltIn = false, exists = false)), null),
                    JobChoice(ModelJob.Voice, listOf(JobOption("v", "On-device voice", "builtin", ModelStatus.Ready, isBuiltIn = true, exists = true)), "v"),
                ),
                speechModels = listOf(ChoiceItem("m1", "OpenAI")),
            ),
            onBack = {},
            onAddAccount = {},
            onEditAccount = {},
            onOpenSettings = {},
            onSetActive = { _, _ -> },
            onSetDictation = {},
        )
    }
}
