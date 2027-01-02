package com.lukeneedham.bar.apps

import com.lukeneedham.common.uitag.testTag
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.app_settings_back
import com.lukeneedham.bar.generated.resources.app_settings_nicknames_help
import com.lukeneedham.bar.generated.resources.app_settings_show
import com.lukeneedham.bar.generated.resources.app_settings_show_help
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.ui.components.AppButton
import org.jetbrains.compose.resources.stringResource

/** All of the page's UI: the app's name, a field for its nicknames and the checkbox for whether Bar shows it. */
@Composable
internal fun AppSettingsPageContent(
    state: AppSettingsUiState,
    onNicknameAdd: (String) -> Unit,
    onNicknameDelete: (String) -> Unit,
    onShownChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    startAdding: Boolean = false,
    startDraft: String = "",
) {
    val theme = AppTheme.current
    var isAdding by remember { mutableStateOf(startAdding) }
    var draft by remember { mutableStateOf(startDraft) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.colors.background)
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                if (state.icon != null) {
                    Image(bitmap = state.icon, contentDescription = null, modifier = Modifier.size(48.dp))
                } else {
                    Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(theme.colors.card.background))
                }
                BasicText(
                    text = state.label,
                    style = TextStyle(
                        color = theme.colors.text,
                        fontFamily = theme.typefaces.body,
                        fontSize = 24.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
            NicknamesSection(
                nicknames = state.nicknames,
                isAdding = isAdding,
                draft = draft,
                onAddStart = { isAdding = true },
                onDraftChange = { draft = it },
                onSave = {
                    onNicknameAdd(draft)
                    draft = ""
                    isAdding = false
                },
                onCancel = {
                    draft = ""
                    isAdding = false
                },
                onDelete = onNicknameDelete,
                addButtonModifier = Modifier.testTag(AppSettingsPageTags.addNicknameButton),
                inputModifier = Modifier.testTag(AppSettingsPageTags.nicknameField),
                saveModifier = Modifier.testTag(AppSettingsPageTags.saveButton),
                nicknameModifier = { Modifier.testTag(AppSettingsPageTags.nickname(it, it)) },
            )
            BasicText(
                text = stringResource(Res.string.app_settings_nicknames_help),
                style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
            )
            CheckboxRow(label = stringResource(Res.string.app_settings_show), isChecked = state.isShown, onCheckedChange = onShownChange)
            BasicText(
                text = stringResource(Res.string.app_settings_show_help),
                style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
            )
        }
        AppButton(text = stringResource(Res.string.app_settings_back), onClick = onBack)
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        AppSettingsPageContent(
            state = AppSettingsUiState(label = "Maps", nicknames = listOf("nav", "directions")),
            onNicknameAdd = {},
            onNicknameDelete = {},
            onShownChange = {},
            onBack = {},
        )
    }
}

@Preview
@Composable
private fun PreviewAdding() {
    AppTheme {
        AppSettingsPageContent(
            state = AppSettingsUiState(label = "Maps", nicknames = listOf("nav")),
            onNicknameAdd = {},
            onNicknameDelete = {},
            onShownChange = {},
            onBack = {},
            startAdding = true,
            startDraft = "directions",
        )
    }
}

@Preview
@Composable
private fun PreviewHidden() {
    AppTheme {
        AppSettingsPageContent(
            state = AppSettingsUiState(label = "Mail", isShown = false),
            onNicknameAdd = {},
            onNicknameDelete = {},
            onShownChange = {},
            onBack = {},
        )
    }
}
