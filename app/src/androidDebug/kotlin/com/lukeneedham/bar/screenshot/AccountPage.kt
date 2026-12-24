package com.lukeneedham.bar.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ProviderKind
import com.lukeneedham.bar.voice.models.ui.AccountPageContent
import com.lukeneedham.bar.voice.models.ui.AccountUiState

/** Rendered by CI to docs/screenshots/<position in order.txt>-AccountPage.png: a custom endpoint, whose fields are an address and a key. */
@Preview
@Composable
private fun AccountPageScreenshot() {
    val state = AccountUiState(
        isLoaded = true,
        isNew = false,
        name = "Home server",
        provider = ProviderKind.Custom,
        baseUrl = "https://llm.example.com/v1",
        apiKey = "sk-example-key",
        modelCount = 2,
        canSave = true,
    )
    AppTheme {
        AccountPageContent(
            state = state,
            onBack = {},
            onNameChange = {},
            onProviderChange = {},
            onBaseUrlChange = {},
            onApiKeyChange = {},
            onToggleKeyShown = {},
            onSave = {},
            onDelete = {},
        )
    }
}
