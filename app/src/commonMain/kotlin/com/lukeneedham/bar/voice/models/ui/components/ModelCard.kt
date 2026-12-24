package com.lukeneedham.bar.voice.models.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.models_active
import com.lukeneedham.bar.generated.resources.models_built_in
import com.lukeneedham.bar.generated.resources.models_job_language
import com.lukeneedham.bar.generated.resources.models_job_speech
import com.lukeneedham.bar.generated.resources.models_job_voice
import com.lukeneedham.bar.generated.resources.models_status_account_missing
import com.lukeneedham.bar.generated.resources.models_status_address_missing
import com.lukeneedham.bar.generated.resources.models_status_key_missing
import com.lukeneedham.bar.generated.resources.models_use
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ModelJob
import com.lukeneedham.bar.voice.models.ui.ModelItem
import com.lukeneedham.bar.voice.models.ui.ModelStatus
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * One model in the list: its name, job, account and the name sent to the provider; a warning when its account cannot work; and a pill when it is
 * the active model of its job, or a button to make it so. A built-in model cannot be opened.
 */
@Composable
internal fun ModelCard(item: ModelItem, onClick: () -> Unit, onUse: () -> Unit, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.colors.card.background)
            .then(if (item.isBuiltIn) Modifier else Modifier.clickable(role = Role.Button, onClick = onClick))
            .sizeIn(minHeight = 48.dp)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText(
                text = item.name,
                style = TextStyle(color = theme.colors.card.text, fontFamily = theme.typefaces.body, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
            )
            val account = item.accountName ?: ""
            val detail = listOf(jobName(item.job), account, item.modelName).filter { it.isNotBlank() }.joinToString(" · ")
            BasicText(
                text = detail,
                style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
            )
            val warning = when (item.status) {
                ModelStatus.Ready -> null
                ModelStatus.KeyMissing -> stringResource(Res.string.models_status_key_missing)
                ModelStatus.AddressMissing -> stringResource(Res.string.models_status_address_missing)
                ModelStatus.AccountMissing -> stringResource(Res.string.models_status_account_missing)
            }
            if (warning != null) {
                BasicText(
                    text = warning,
                    style = TextStyle(color = theme.colors.status.failed, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
                )
            } else if (item.isBuiltIn) {
                BasicText(
                    text = stringResource(Res.string.models_built_in),
                    style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
                )
            }
        }
        if (item.isActive) {
            BasicText(
                text = stringResource(Res.string.models_active),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(theme.colors.accent.background)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                style = TextStyle(color = theme.colors.accent.text, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
            )
        } else {
            BasicText(
                text = stringResource(Res.string.models_use),
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(role = Role.Button, onClick = onUse)
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                style = TextStyle(color = theme.colors.accent.background, fontFamily = theme.typefaces.body, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
            )
        }
    }
}

@Composable
private fun jobName(job: ModelJob): String = stringResource(
    when (job) {
        ModelJob.SpeechToText -> Res.string.models_job_speech
        ModelJob.LanguageModel -> Res.string.models_job_language
        ModelJob.Voice -> Res.string.models_job_voice
    },
)

@Preview
@Composable
private fun Preview() {
    AppTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
            ModelCard(ModelItem("a", "Fast transcriber", ModelJob.SpeechToText, "Groq", "whisper-large-v3-turbo", true, ModelStatus.Ready, false), onClick = {}, onUse = {})
            ModelCard(ModelItem("b", "Chat", ModelJob.LanguageModel, "OpenAI", "gpt-4o-mini", false, ModelStatus.KeyMissing, false), onClick = {}, onUse = {})
            ModelCard(ModelItem("c", "On-device recognizer", ModelJob.SpeechToText, "Phone", "", false, ModelStatus.Ready, true), onClick = {}, onUse = {})
        }
    }
}
