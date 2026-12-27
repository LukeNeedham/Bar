package com.lukeneedham.bar.apps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.bar.nicknames.InstalledAppsGateway
import com.lukeneedham.bar.nicknames.NicknameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The settings within Bar of the one app [packageName]. */
class AppSettingsViewModel(
    private val packageName: String,
    private val nicknames: NicknameRepository,
    private val hiddenApps: HiddenAppsRepository,
    private val installedApps: InstalledAppsGateway,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppSettingsUiState())
    val uiState: StateFlow<AppSettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // Read once: from then on the page's own state is the truth, so typing never fights a reload
            val app = installedApps.load().firstOrNull { it.packageName == packageName }
            _uiState.value = AppSettingsUiState(
                label = app?.label ?: packageName,
                icon = app?.icon,
                nicknames = nicknames.nicknames.first()[packageName].orEmpty(),
                isShown = packageName !in hiddenApps.hidden.first(),
            )
        }
    }

    fun onNicknamesChange(text: String) {
        _uiState.update { it.copy(nicknames = text) }
        viewModelScope.launch { nicknames.set(packageName, text) }
    }

    fun onShownChange(isShown: Boolean) {
        _uiState.update { it.copy(isShown = isShown) }
        viewModelScope.launch { hiddenApps.setHidden(packageName, isHidden = !isShown) }
    }
}
