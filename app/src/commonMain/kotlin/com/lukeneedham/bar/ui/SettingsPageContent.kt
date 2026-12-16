package com.lukeneedham.bar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.app_info_open
import com.lukeneedham.bar.generated.resources.auto_restore_warning
import com.lukeneedham.bar.generated.resources.auto_restore_warning_title
import com.lukeneedham.bar.generated.resources.restricted_hint
import com.lukeneedham.bar.generated.resources.settings_hint
import com.lukeneedham.bar.generated.resources.settings_nicknames_hint
import com.lukeneedham.bar.generated.resources.settings_nicknames_open
import com.lukeneedham.bar.generated.resources.settings_title
import com.lukeneedham.bar.generated.resources.settings_voice_hint
import com.lukeneedham.bar.generated.resources.settings_voice_open
import com.lukeneedham.bar.generated.resources.status_accessibility_title
import com.lukeneedham.bar.generated.resources.status_off
import com.lukeneedham.bar.generated.resources.status_on
import com.lukeneedham.bar.generated.resources.status_open
import com.lukeneedham.bar.generated.resources.status_usage_title
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.common.ui.DebugButton
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun SettingsPageContent(
    state: SettingsUiState,
    onOpenAccessibility: () -> Unit,
    onOpenUsageAccess: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenVoiceSettings: () -> Unit,
    onOpenNicknames: () -> Unit,
    onOpenDebug: () -> Unit,
) {
    val theme = AppTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BasicText(
            text = stringResource(Res.string.settings_title),
            style = TextStyle(
                color = theme.onBackground,
                fontFamily = theme.fontFamily,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )
        BasicText(
            text = stringResource(Res.string.settings_hint),
            style = TextStyle(color = theme.onBackground, fontFamily = theme.fontFamily, fontSize = 14.sp, lineHeight = 20.sp),
        )
        PermissionRow(
            title = stringResource(Res.string.status_accessibility_title),
            isOk = state.isAccessibilityOk,
            onOpen = onOpenAccessibility,
        )
        // A sideloaded app's accessibility switch is greyed out until "Allow restricted settings" is chosen on its app info page
        BasicText(
            text = stringResource(Res.string.restricted_hint),
            style = TextStyle(color = theme.onBackground, fontFamily = theme.fontFamily, fontSize = 14.sp, lineHeight = 20.sp),
        )
        AppButton(text = stringResource(Res.string.app_info_open), onClick = onOpenAppInfo)
        if (!state.isAutoRestoreOk) {
            Column(
                modifier = Modifier.fillMaxWidth().background(theme.error.copy(alpha = 0.15f)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                BasicText(
                    text = stringResource(Res.string.auto_restore_warning_title),
                    style = TextStyle(color = theme.error, fontFamily = theme.fontFamily, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium),
                )
                BasicText(
                    text = stringResource(Res.string.auto_restore_warning),
                    style = TextStyle(color = theme.onBackground, fontFamily = theme.fontFamily, fontSize = 14.sp, lineHeight = 20.sp),
                )
            }
        }
        PermissionRow(
            title = stringResource(Res.string.status_usage_title),
            isOk = state.isUsageAccessOk,
            onOpen = onOpenUsageAccess,
        )
        BasicText(
            text = stringResource(Res.string.settings_voice_hint),
            style = TextStyle(color = theme.onBackground, fontFamily = theme.fontFamily, fontSize = 14.sp, lineHeight = 20.sp),
        )
        AppButton(text = stringResource(Res.string.settings_voice_open), onClick = onOpenVoiceSettings)
        BasicText(
            text = stringResource(Res.string.settings_nicknames_hint),
            style = TextStyle(color = theme.onBackground, fontFamily = theme.fontFamily, fontSize = 14.sp, lineHeight = 20.sp),
        )
        AppButton(text = stringResource(Res.string.settings_nicknames_open), onClick = onOpenNicknames)
        // Draws nothing unless debugging is on, so it stays in the layout for release builds
        if (state.isDebugEnabled) DebugButton(onClick = onOpenDebug)
    }
}

/** One permission: its [title], whether it is on, and a button to its system page. */
@Composable
private fun PermissionRow(title: String, isOk: Boolean, onOpen: () -> Unit) {
    val theme = AppTheme.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            BasicText(
                text = title,
                style = TextStyle(
                    color = theme.onBackground,
                    fontFamily = theme.fontFamily,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            val status: Color = if (isOk) theme.primary else theme.error
            BasicText(
                text = stringResource(if (isOk) Res.string.status_on else Res.string.status_off),
                style = TextStyle(color = status, fontFamily = theme.fontFamily, fontSize = 14.sp, lineHeight = 20.sp),
            )
        }
        AppButton(text = stringResource(Res.string.status_open), onClick = onOpen)
    }
}

/** For Android Studio while building the page: one permission missing. */
@Preview
@Composable
private fun Preview() {
    AppTheme {
        SettingsPageContent(
            state = SettingsUiState(isDebugEnabled = true, isAccessibilityOk = true, isUsageAccessOk = false, isAutoRestoreOk = false),
            onOpenAccessibility = {},
            onOpenUsageAccess = {},
            onOpenAppInfo = {},
            onOpenVoiceSettings = {},
            onOpenNicknames = {},
            onOpenDebug = {},
        )
    }
}
