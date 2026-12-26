package com.lukeneedham.bar.voice.models.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.models_job_language
import com.lukeneedham.bar.generated.resources.models_job_speech
import com.lukeneedham.bar.generated.resources.models_job_voice
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.models.ui.ChoiceItem
import com.lukeneedham.bar.voice.models.ui.JobChoice
import com.lukeneedham.bar.voice.models.ui.JobOption
import com.lukeneedham.bar.voice.models.ui.ModelStatus
import org.jetbrains.compose.resources.stringResource

/** The use cases, each with what can do it and the one in use, and the choice of the speech model of Dictate. */
@Composable
internal fun JobsCard(
    jobs: List<JobChoice>,
    speechModels: List<ChoiceItem>,
    dictationModelId: String?,
    onSetActive: (ModelJob, String) -> Unit,
    onOpenSettings: (String) -> Unit,
    onSetDictation: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = AppTheme.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.colors.card.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        jobs.forEach { choice ->
            JobChoiceGroup(
                title = stringResource(jobTitle(choice.job)),
                options = choice.options,
                activeId = choice.activeId,
                onSelect = { id -> onSetActive(choice.job, id) },
                onSettings = onOpenSettings,
            )
        }
        DictationDropdown(speechModels = speechModels, selectedId = dictationModelId, onSelect = onSetDictation)
    }
}

private fun jobTitle(job: ModelJob) = when (job) {
    ModelJob.SpeechToText -> Res.string.models_job_speech
    ModelJob.LanguageModel -> Res.string.models_job_language
    ModelJob.Voice -> Res.string.models_job_voice
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        JobsCard(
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
            dictationModelId = null,
            onSetActive = { _, _ -> },
            onOpenSettings = {},
            onSetDictation = {},
        )
    }
}

@Preview
@Composable
private fun PreviewPhoneOnly() {
    AppTheme {
        JobsCard(
            jobs = listOf(
                JobChoice(ModelJob.SpeechToText, listOf(JobOption("device", "On-device recognizer", "builtin", ModelStatus.Ready, isBuiltIn = true, exists = true)), "device"),
                JobChoice(ModelJob.Voice, listOf(JobOption("v", "On-device voice", "builtin", ModelStatus.Ready, isBuiltIn = true, exists = true)), "v"),
            ),
            speechModels = emptyList(),
            dictationModelId = null,
            onSetActive = { _, _ -> },
            onOpenSettings = {},
            onSetDictation = {},
        )
    }
}

@Preview
@Composable
private fun PreviewEmpty() {
    AppTheme {
        JobsCard(jobs = emptyList(), speechModels = emptyList(), dictationModelId = null, onSetActive = { _, _ -> }, onOpenSettings = {}, onSetDictation = {})
    }
}
