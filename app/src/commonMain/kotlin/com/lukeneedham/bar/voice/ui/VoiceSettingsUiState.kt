package com.lukeneedham.bar.voice.ui

import com.lukeneedham.bar.voice.bike.BikeSettings
import com.lukeneedham.bar.voice.usage.SpeechUsageTotal

data class VoiceSettingsUiState(
    val permissions: List<PermissionItem> = emptyList(),
    val settings: BikeSettings = BikeSettings(),
    /** Bike Mode did not start because no wired headset is plugged in. */
    val isHeadsetMissing: Boolean = false,
    val isSpotifyConnected: Boolean = false,
    /** What each speech model has been used for, per model. */
    val usage: List<SpeechUsageTotal> = emptyList(),
)
