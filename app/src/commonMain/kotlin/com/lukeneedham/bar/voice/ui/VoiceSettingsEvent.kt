package com.lukeneedham.bar.voice.ui

sealed interface VoiceSettingsEvent {
    data object OpenBikeMode : VoiceSettingsEvent
}
