package com.lukeneedham.bar.voice.models.ui

import com.lukeneedham.bar.voice.models.ProviderKind

/** An account as the list shows it. */
data class AccountItem(
    val id: String,
    val name: String,
    val provider: ProviderKind,
    val status: AccountStatus,
    val modelCount: Int,
    /** Built in: always there, and it can be neither edited nor deleted. */
    val isBuiltIn: Boolean,
)
