package com.lukeneedham.bar.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.ui.SettingsPageContent
import com.lukeneedham.bar.ui.SettingsUiState
import com.lukeneedham.bar.ui.theme.AppTheme

/** Rendered by CI to docs/screenshots/<position in order.txt>-SettingsPage.png: accessibility on, usage access still to grant. */
@Preview
@Composable
private fun SettingsPageScreenshot() {
    val state = SettingsUiState(isDebugEnabled = true, isAccessibilityOk = true, isUsageAccessOk = false)
    AppTheme {
        SettingsPageContent(state = state, onOpenAccessibility = {}, onOpenUsageAccess = {}, onOpenAppInfo = {}, onOpenVoiceSettings = {}, onOpenModels = {}, onOpenSpotify = {}, onOpenNicknames = {}, onOpenContacts = {}, onOpenDebug = {})
    }
}
