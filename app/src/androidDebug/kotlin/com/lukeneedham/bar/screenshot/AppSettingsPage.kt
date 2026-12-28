package com.lukeneedham.bar.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.apps.AppSettingsPageContent
import com.lukeneedham.bar.apps.AppSettingsUiState
import com.lukeneedham.bar.ui.theme.AppTheme

/** Rendered by CI to docs/screenshots/<position in order.txt>-AppSettingsPage.png. */
@Preview
@Composable
private fun AppSettingsPageScreenshot() {
    val state = AppSettingsUiState(label = "Maps", nicknames = listOf("nav", "directions"), isShown = true)
    AppTheme { AppSettingsPageContent(state = state, onNicknameAdd = {}, onNicknameDelete = {}, onShownChange = {}, onBack = {}) }
}
