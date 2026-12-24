package com.lukeneedham.bar.voice.models.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.account_address
import com.lukeneedham.bar.generated.resources.account_address_optional
import com.lukeneedham.bar.generated.resources.account_delete
import com.lukeneedham.bar.generated.resources.account_delete_note
import com.lukeneedham.bar.generated.resources.account_hide_key
import com.lukeneedham.bar.generated.resources.account_key
import com.lukeneedham.bar.generated.resources.account_key_optional
import com.lukeneedham.bar.generated.resources.account_name
import com.lukeneedham.bar.generated.resources.account_provider
import com.lukeneedham.bar.generated.resources.account_save
import com.lukeneedham.bar.generated.resources.account_show_key
import com.lukeneedham.bar.generated.resources.account_title_edit
import com.lukeneedham.bar.generated.resources.account_title_new
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.models.ProviderKind
import com.lukeneedham.bar.voice.ui.components.AppButton
import com.lukeneedham.bar.voice.ui.components.AppDropdown
import com.lukeneedham.bar.voice.ui.components.AppDropdownOption
import com.lukeneedham.bar.voice.ui.components.AppTextField
import com.lukeneedham.bar.voice.ui.components.BackIconButton
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * All of the page's UI. `internal`: the screenshots of the app use it too. The fields follow the provider: a key for OpenAI and Groq; an address
 * and an optional key for a custom endpoint. An address is also shown for OpenAI and Groq when one was saved (an old setting).
 */
@Composable
internal fun AccountPageContent(
    state: AccountUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onProviderChange: (ProviderKind) -> Unit,
    onBaseUrlChange: (String) -> Unit,
    onApiKeyChange: (String) -> Unit,
    onToggleKeyShown: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
) {
    val theme = AppTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.colors.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            BackIconButton(onClick = onBack)
            BasicText(
                text = stringResource(if (state.isNew) Res.string.account_title_new else Res.string.account_title_edit),
                style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold),
            )
        }
        AppDropdown(
            label = stringResource(Res.string.account_provider),
            options = state.providers.map { AppDropdownOption(it.name, it.displayName) },
            selectedId = state.provider.name,
            onSelect = { name -> state.providers.firstOrNull { it.name == name }?.let(onProviderChange) },
        )
        AppTextField(label = stringResource(Res.string.account_name), value = state.name, onValueChange = onNameChange)
        if (state.provider.needsAddress) {
            AppTextField(label = stringResource(Res.string.account_address), value = state.baseUrl, onValueChange = onBaseUrlChange)
        } else if (state.baseUrl.isNotBlank()) {
            AppTextField(
                label = stringResource(Res.string.account_address_optional, state.provider.defaultBaseUrl),
                value = state.baseUrl,
                onValueChange = onBaseUrlChange,
            )
        }
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppTextField(
                label = stringResource(if (state.provider.needsKey) Res.string.account_key else Res.string.account_key_optional),
                value = state.apiKey,
                onValueChange = onApiKeyChange,
                isMasked = !state.isKeyShown,
                modifier = Modifier.weight(1f),
            )
            AppButton(
                text = stringResource(if (state.isKeyShown) Res.string.account_hide_key else Res.string.account_show_key),
                onClick = onToggleKeyShown,
            )
        }
        AppButton(text = stringResource(Res.string.account_save), onClick = onSave)
        if (!state.isNew) {
            BasicText(
                text = stringResource(Res.string.account_delete_note, state.modelCount),
                style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
            )
            AppButton(text = stringResource(Res.string.account_delete), onClick = onDelete)
        }
    }
}

/** For Android Studio while building the page: an existing custom account. */
@Preview
@Composable
private fun Preview() {
    AppTheme {
        AccountPageContent(
            state = AccountUiState(
                isLoaded = true,
                isNew = false,
                name = "My server",
                provider = ProviderKind.Custom,
                baseUrl = "https://llm.example.com/v1",
                apiKey = "sk-example",
                modelCount = 2,
                canSave = true,
            ),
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
