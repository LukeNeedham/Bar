package com.lukeneedham.bar.ui

data class SettingsUiState(
    /** Whether the debug pages are on (debug builds): the page shows the way to them only then. */
    val isDebugEnabled: Boolean,
    val isAccessibilityOk: Boolean,
    val isUsageAccessOk: Boolean,
)
