package com.lukeneedham.bar.nicknames.ui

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

class NicknamesViewModel(
    private val repository: NicknameRepository,
    private val installedApps: InstalledAppsGateway,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NicknamesUiState())
    val uiState: StateFlow<NicknamesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // Read once: from then on the page's own text is the truth, so typing never fights a reload
            val saved = repository.nicknames.first()
            val apps = installedApps.load().map { NicknameItem(it.packageName, it.label, it.icon, saved[it.packageName].orEmpty()) }
            _uiState.value = NicknamesUiState(apps)
        }
    }

    fun onNicknamesChange(packageName: String, text: String) {
        _uiState.update { state ->
            state.copy(apps = state.apps.map { if (it.packageName == packageName) NicknameItem(it.packageName, it.label, it.icon, text) else it })
        }
        viewModelScope.launch { repository.set(packageName, text) }
    }
}
