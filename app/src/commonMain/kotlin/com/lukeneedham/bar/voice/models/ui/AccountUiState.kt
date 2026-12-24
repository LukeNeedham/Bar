package com.lukeneedham.bar.voice.models.ui

import com.lukeneedham.bar.voice.models.ProviderKind

data class AccountUiState(
    val isLoaded: Boolean = false,
    val isNew: Boolean = true,
    val name: String = "",
    val provider: ProviderKind = ProviderKind.OpenAi,
    /** The providers that an account can be made for. */
    val providers: List<ProviderKind> = ProviderKind.entries.filterNot { it.isBuiltIn },
    val baseUrl: String = "",
    val apiKey: String = "",
    val isKeyShown: Boolean = false,
    /** How many models use the account: they are deleted with it. */
    val modelCount: Int = 0,
    val canSave: Boolean = false,
)
