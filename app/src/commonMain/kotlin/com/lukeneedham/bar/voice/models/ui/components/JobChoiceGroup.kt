package com.lukeneedham.bar.voice.models.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.models_none
import com.lukeneedham.bar.generated.resources.models_option_settings
import com.lukeneedham.bar.generated.resources.models_status_account_missing
import com.lukeneedham.bar.generated.resources.models_status_address_missing
import com.lukeneedham.bar.generated.resources.models_status_key_missing
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ui.JobOption
import com.lukeneedham.bar.voice.models.ui.ModelStatus
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * One use case: its [title] and a button for everything that can do it. The one in use ([activeId]) is filled and, unless it is the phone's own, has
 * a Settings link (the model name, the voice, a sample); a tap on another makes it the one in use. An option that cannot work yet says why.
 */
@Composable
internal fun JobChoiceGroup(
    title: String,
    options: List<JobOption>,
    activeId: String?,
    onSelect: (String) -> Unit,
    onSettings: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = AppTheme.current
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BasicText(
            text = title,
            style = TextStyle(color = theme.colors.card.text, fontFamily = theme.typefaces.body, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
        )
        if (options.none { it.id == activeId }) {
            BasicText(
                text = stringResource(Res.string.models_none),
                style = TextStyle(color = theme.colors.status.warning, fontFamily = theme.typefaces.body, fontSize = 14.sp, lineHeight = 20.sp),
            )
        }
        options.forEach { option ->
            val selected = option.id == activeId
            val shape = RoundedCornerShape(12.dp)
            val textColor = if (selected) theme.colors.accent.text else theme.colors.card.text
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .sizeIn(minHeight = 48.dp)
                    .clip(shape)
                    .background(if (selected) theme.colors.accent.background else Color.Transparent)
                    .border(1.dp, if (selected) theme.colors.accent.background else theme.colors.border, shape)
                    .selectable(selected = selected, role = Role.RadioButton, onClick = { onSelect(option.id) })
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BasicText(
                        text = option.name,
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 10.dp),
                        style = TextStyle(
                            color = textColor,
                            fontFamily = theme.typefaces.body,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                    )
                    if (selected && !option.isBuiltIn) {
                        BasicText(
                            text = stringResource(Res.string.models_option_settings),
                            modifier = Modifier
                                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                .clickable(role = Role.Button, onClick = { onSettings(option.id) })
                                .padding(horizontal = 8.dp, vertical = 14.dp),
                            style = TextStyle(color = textColor, fontFamily = theme.typefaces.body, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
                        )
                    }
                }
                val warning = when (option.status) {
                    ModelStatus.Ready -> null
                    ModelStatus.KeyMissing -> stringResource(Res.string.models_status_key_missing)
                    ModelStatus.AddressMissing -> stringResource(Res.string.models_status_address_missing)
                    ModelStatus.AccountMissing -> stringResource(Res.string.models_status_account_missing)
                }
                if (warning != null) {
                    BasicText(
                        text = warning,
                        modifier = Modifier.padding(bottom = 8.dp),
                        style = TextStyle(color = if (selected) theme.colors.accent.text else theme.colors.status.failed, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            JobChoiceGroup(
                title = "Voice",
                options = listOf(
                    JobOption("a", "On-device voice", "builtin", ModelStatus.Ready, isBuiltIn = true, exists = true),
                    JobOption("b", "OpenAI", "openai", ModelStatus.Ready, isBuiltIn = false, exists = true),
                    JobOption("c", "ElevenLabs", "eleven", ModelStatus.KeyMissing, isBuiltIn = false, exists = false),
                ),
                activeId = "b",
                onSelect = {},
                onSettings = {},
            )
            JobChoiceGroup(title = "Language model", options = emptyList(), activeId = null, onSelect = {}, onSettings = {})
        }
    }
}
