package com.lukeneedham.bar.voice.ui

import com.lukeneedham.bar.voice.bike.BikeSettings

data class VoiceSettingsUiState(
    val permissions: List<PermissionItem> = emptyList(),
    val settings: BikeSettings = BikeSettings(),
    /** Bike Mode did not start because no wired headset is plugged in. */
    val isHeadsetMissing: Boolean = false,
    val isSpotifyConnected: Boolean = false,
)
