package com.lukeneedham.bar.apps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.bar.nicknames.InstalledAppsGateway
import com.lukeneedham.bar.nicknames.NicknameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class AppsViewModel(
    private val nicknames: NicknameRepository,
    private val hiddenApps: HiddenAppsRepository,
    private val installedApps: InstalledAppsGateway,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppsUiState())
    val uiState: StateFlow<AppsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val installed = installedApps.load()
            // Combined, so the list is right again when the user comes back from an app's settings
            combine(nicknames.nicknames, hiddenApps.hidden) { saved, hidden ->
                installed.map { AppItem(it.packageName, it.label, it.icon, saved[it.packageName].orEmpty(), it.packageName in hidden) }
            }.collect { _uiState.value = AppsUiState(it) }
        }
    }

    fun onShownChange(packageName: String, isShown: Boolean) {
        viewModelScope.launch { hiddenApps.setHidden(packageName, isHidden = !isShown) }
    }
}
