package com.lukeneedham.bar.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.voice.bike.BikeSettings
import com.lukeneedham.bar.voice.permission.Permission
import com.lukeneedham.bar.voice.ui.PermissionItem
import com.lukeneedham.bar.voice.ui.VoiceSettingsPageContent
import com.lukeneedham.bar.voice.ui.VoiceSettingsUiState
import com.lukeneedham.bar.ui.theme.AppTheme

/** Rendered by CI to docs/screenshots/<position in order.txt>-VoiceSettingsPage.png. */
@Preview
@Composable
private fun VoiceSettingsPageScreenshot() {
    val state = VoiceSettingsUiState(
        permissions = listOf(
            PermissionItem(Permission.Microphone, isGranted = true),
            PermissionItem(Permission.NotificationAccess, isGranted = true),
            PermissionItem(Permission.Accessibility, isGranted = false),
            PermissionItem(Permission.Overlay, isGranted = false),
            PermissionItem(Permission.Battery, isGranted = true),
        ),
        settings = BikeSettings(aliasesText = "judith, judy = Judith Smith | 1 Example Road, Town"),
    )
    AppTheme {
        VoiceSettingsPageContent(
            state = state,
            onOpenCommands = {},
            onOpenVoiceTest = {},
            onOpenNotes = {},
            onStartBikeMode = {},
            onGrant = {},
            onOpenAppInfo = {},
            onConnectSpotify = {},
            onSettingsChange = {},
        )
    }
}
