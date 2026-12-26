package com.lukeneedham.bar.voice.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.bar.voice.bike.SettingsRepository
import com.lukeneedham.bar.voice.spotify.RemoteResult
import com.lukeneedham.bar.voice.spotify.SpotifyAccount
import com.lukeneedham.bar.voice.spotify.SpotifyRemote
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The Spotify settings page: the client ID, the Web API sign in (search) and letting Spotify allow Bar (the App Remote, which plays). */
class SpotifySettingsViewModel(
    private val settings: SettingsRepository,
    private val account: SpotifyAccount,
    private val remote: SpotifyRemote,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SpotifySettingsUiState())
    val uiState: StateFlow<SpotifySettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = settings.load()
            // Not over what was typed while the settings were being read
            _uiState.update { if (it.clientId.isEmpty()) it.copy(clientId = saved.spotifyClientId) else it }
        }
    }

    /** The sign in is done in the browser: look again when the page is shown again. */
    fun refresh() {
        viewModelScope.launch {
            val connected = account.isConnected()
            _uiState.update { it.copy(isConnected = connected) }
        }
    }

    fun onClientIdChange(clientId: String) {
        _uiState.update { it.copy(clientId = clientId) }
        // Only the client ID is changed: the rest of the settings is read again, not taken from another page
        viewModelScope.launch { settings.save(settings.load().copy(spotifyClientId = clientId)) }
    }

    fun onConnect() {
        account.startLogin(_uiState.value.clientId)
    }

    /** Connects to the Spotify app now, so that Spotify asks to allow Bar (the first time). */
    fun onAllowNow() = startAllow(delaySeconds = 0)

    /** The same after a countdown, to open Spotify and leave it in front first. */
    fun onAllowLater() = startAllow(delaySeconds = allowDelaySeconds)

    private fun startAllow(delaySeconds: Int) {
        if (_uiState.value.remote.phase != SpotifyProbePhase.Idle) return
        viewModelScope.launch {
            for (left in delaySeconds downTo 1) {
                setRemote(SpotifyProbeUiState(SpotifyProbePhase.Waiting, secondsLeft = left, result = _uiState.value.remote.result))
                delay(1000)
            }
            setRemote(SpotifyProbeUiState(SpotifyProbePhase.Playing, result = _uiState.value.remote.result))
            val result = try {
                remote.connect()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                RemoteResult.Failed("connect", e::class.simpleName.orEmpty(), e.message.orEmpty())
            }
            setRemote(SpotifyProbeUiState(SpotifyProbePhase.Idle, result = result))
        }
    }

    private fun setRemote(state: SpotifyProbeUiState) {
        _uiState.update { it.copy(remote = state) }
    }

    private companion object {
        const val allowDelaySeconds = 10
    }
}
