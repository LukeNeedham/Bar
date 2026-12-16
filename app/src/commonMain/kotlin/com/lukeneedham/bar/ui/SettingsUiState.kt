package com.lukeneedham.bar.ui

data class SettingsUiState(
    /** Whether the debug pages are on (debug builds): the page shows the way to them only then. */
    val isDebugEnabled: Boolean,
    val isAccessibilityOk: Boolean,
    val isUsageAccessOk: Boolean,
    /** Whether the permission to switch accessibility back on after an update was given; the page warns when it was not. */
    val isAutoRestoreOk: Boolean,
)
