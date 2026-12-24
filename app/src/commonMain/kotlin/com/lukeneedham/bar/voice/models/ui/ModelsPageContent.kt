package com.lukeneedham.bar.voice.models.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.models_accounts_help
import com.lukeneedham.bar.generated.resources.models_accounts_title
import com.lukeneedham.bar.generated.resources.models_add_account
import com.lukeneedham.bar.generated.resources.models_add_model
import com.lukeneedham.bar.generated.resources.models_dictation_help
import com.lukeneedham.bar.generated.resources.models_dictation_label
import com.lukeneedham.bar.generated.resources.models_dictation_same
import com.lukeneedham.bar.generated.resources.models_in_use_title
import com.lukeneedham.bar.generated.resources.models_intro
import com.lukeneedham.bar.generated.resources.models_job_language
import com.lukeneedham.bar.generated.resources.models_job_speech
import com.lukeneedham.bar.generated.resources.models_job_voice
import com.lukeneedham.bar.generated.resources.models_models_help
import com.lukeneedham.bar.generated.resources.models_models_title
import com.lukeneedham.bar.generated.resources.models_on_phone
import com.lukeneedham.bar.generated.resources.models_title
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.models.ProviderKind
import com.lukeneedham.bar.voice.models.ui.components.AccountCard
import com.lukeneedham.bar.voice.models.ui.components.JobChoiceGroup
import com.lukeneedham.bar.voice.models.ui.components.ModelCard
import com.lukeneedham.bar.voice.ui.components.AppButton
import com.lukeneedham.bar.voice.ui.components.AppDropdown
import com.lukeneedham.bar.voice.ui.components.AppDropdownOption
import com.lukeneedham.bar.voice.ui.components.BackIconButton
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun ModelsPageContent(
    state: ModelsUiState,
    onBack: () -> Unit,
    onAddAccount: () -> Unit,
    onEditAccount: (String) -> Unit,
    onAddModel: () -> Unit,
    onEditModel: (String) -> Unit,
    onSetActive: (String) -> Unit,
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
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            BackIconButton(onClick = onBack)
            BasicText(
                text = stringResource(Res.string.models_title),
                style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold),
            )
        }
        Hint(stringResource(Res.string.models_intro))

        SectionTitle(stringResource(Res.string.models_in_use_title))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(theme.colors.card.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            state.jobs.forEach { choice ->
                JobChoiceGroup(
                    title = jobTitle(choice.job),
                    options = choice.options,
                    activeId = choice.activeId,
                    onSelect = onSetActive,
                )
            }
            val same = AppDropdownOption("", stringResource(Res.string.models_dictation_same))
            AppDropdown(
                label = stringResource(Res.string.models_dictation_label),
                options = listOf(same) + state.speechModels.map { AppDropdownOption(it.id, it.name) },
                selectedId = state.dictationModelId ?: "",
                onSelect = onSetDictation,
            )
            Hint(stringResource(Res.string.models_dictation_help))
        }

        SectionTitle(stringResource(Res.string.models_accounts_title))
        Hint(stringResource(Res.string.models_accounts_help))
        state.accounts.forEach { account ->
            AccountCard(item = account, onClick = { onEditAccount(account.id) })
        }
        AppButton(text = stringResource(Res.string.models_add_account), onClick = onAddAccount)

        SectionTitle(stringResource(Res.string.models_models_title))
        Hint(stringResource(Res.string.models_models_help))
        // The models of each account together, and the ones that need no account (the phone's own) last
        val (builtIn, ofAccounts) = state.models.partition { it.isBuiltIn }
        ofAccounts.groupBy { it.accountName.orEmpty() }.forEach { (accountName, models) ->
            GroupTitle(accountName)
            models.forEach { model -> ModelCard(item = model, onClick = { onEditModel(model.id) }) }
        }
        if (builtIn.isNotEmpty()) {
            GroupTitle(stringResource(Res.string.models_on_phone))
            builtIn.forEach { model -> ModelCard(item = model, onClick = { onEditModel(model.id) }) }
        }
        AppButton(text = stringResource(Res.string.models_add_model), onClick = onAddModel)
    }
}

@Composable
private fun jobTitle(job: ModelJob): String = stringResource(
    when (job) {
        ModelJob.SpeechToText -> Res.string.models_job_speech
        ModelJob.LanguageModel -> Res.string.models_job_language
        ModelJob.Voice -> Res.string.models_job_voice
    },
)

@Composable
private fun SectionTitle(text: String) {
    val theme = AppTheme.current
    BasicText(
        text = text,
        modifier = Modifier.padding(top = 8.dp),
        style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium),
    )
}

@Composable
private fun GroupTitle(text: String) {
    val theme = AppTheme.current
    BasicText(
        text = text,
        style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    )
}

@Composable
private fun Hint(text: String) {
    val theme = AppTheme.current
    BasicText(
        text = text,
        style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
    )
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
                models = listOf(
                    ModelItem("m1", "Speech", ModelJob.SpeechToText, "OpenAI", "gpt-4o-transcribe", true, ModelStatus.Ready, false),
                    ModelItem("m2", "Chat", ModelJob.LanguageModel, "Groq", "llama-3.3-70b-versatile", false, ModelStatus.KeyMissing, false),
                    ModelItem("m3", "On-device recognizer", ModelJob.SpeechToText, "Phone", "", false, ModelStatus.Ready, true),
                ),
                jobs = listOf(
                    JobChoice(ModelJob.SpeechToText, listOf(ChoiceItem("m1", "Speech")), "m1"),
                    JobChoice(ModelJob.LanguageModel, listOf(ChoiceItem("m2", "Chat")), null),
                    JobChoice(ModelJob.Voice, listOf(ChoiceItem("v", "On-device voice")), "v"),
                ),
                speechModels = listOf(ChoiceItem("m1", "Speech")),
            ),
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
