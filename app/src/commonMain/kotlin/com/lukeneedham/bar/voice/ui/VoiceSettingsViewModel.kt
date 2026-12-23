package com.lukeneedham.bar.voice.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.bar.voice.bike.BikeModeController
import com.lukeneedham.bar.voice.bike.BikeSettings
import com.lukeneedham.bar.voice.bike.SettingsRepository
import com.lukeneedham.bar.voice.permission.Permission
import com.lukeneedham.bar.voice.permission.PermissionsGateway
import com.lukeneedham.bar.voice.spotify.SpotifyAccount
import com.lukeneedham.bar.voice.usage.SpeechUsageRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class VoiceSettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val permissions: PermissionsGateway,
    private val bikeMode: BikeModeController,
    private val spotify: SpotifyAccount,
    private val usage: SpeechUsageRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(VoiceSettingsUiState(permissions = permissionItems()))
    val uiState: StateFlow<VoiceSettingsUiState> = _uiState.asStateFlow()

    private val _events = Channel<VoiceSettingsEvent>(Channel.BUFFERED)
    val events: Flow<VoiceSettingsEvent> = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            val saved = settingsRepository.load()
            _uiState.update { it.copy(settings = saved) }
        }
        viewModelScope.launch {
            usage.totals.collect { totals -> _uiState.update { it.copy(usage = totals) } }
        }
    }

    fun onResetUsage() {
        viewModelScope.launch { usage.reset() }
    }

    /** The user may have granted something in the system screen: look again. */
    fun refreshPermissions() {
        _uiState.update { it.copy(permissions = permissionItems()) }
        viewModelScope.launch {
            val connected = spotify.isConnected()
            _uiState.update { it.copy(isSpotifyConnected = connected) }
        }
    }

    fun onConnectSpotify() {
        spotify.startLogin(_uiState.value.settings.spotifyClientId)
    }

    fun onGrant(permission: Permission) {
        permissions.openSettings(permission)
    }

    fun onOpenAppInfo() {
        permissions.openAppInfo()
    }

    fun onSettingsChange(settings: BikeSettings) {
        _uiState.update { it.copy(settings = settings) }
        viewModelScope.launch { settingsRepository.save(settings) }
    }

    fun onStartBikeMode() {
        val started = bikeMode.enter()
        _uiState.update { it.copy(isHeadsetMissing = !started) }
        if (started) _events.trySend(VoiceSettingsEvent.OpenBikeMode)
    }

    private fun permissionItems() = Permission.entries.map { PermissionItem(it, permissions.isGranted(it)) }
}
