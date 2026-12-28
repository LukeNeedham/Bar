package com.lukeneedham.bar.apps

import androidx.compose.ui.graphics.ImageBitmap

/** What the settings of one app show: its name and icon, its nicknames, and whether Bar shows it. */
data class AppSettingsUiState(
    val label: String = "",
    val icon: ImageBitmap? = null,
    val nicknames: List<String> = emptyList(),
    val isShown: Boolean = true,
)
