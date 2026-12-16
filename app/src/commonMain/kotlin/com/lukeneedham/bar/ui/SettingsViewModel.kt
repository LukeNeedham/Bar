package com.lukeneedham.bar.ui

import androidx.lifecycle.ViewModel
import com.lukeneedham.bar.SetupStatus
import com.lukeneedham.bar.SystemSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Reads which permissions are granted, again on every [refresh] (when the user comes back from the system's pages). */
class SettingsViewModel(
    private val isDebugEnabled: Boolean,
    private val setupStatus: SetupStatus,
    private val systemSettings: SystemSettings,
) : ViewModel() {

    private val _uiState = MutableStateFlow(load())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun refresh() {
        _uiState.value = load()
    }

    fun onOpenAccessibility() = systemSettings.openAccessibility()

    fun onOpenUsageAccess() = systemSettings.openUsageAccess()

    fun onOpenAppInfo() = systemSettings.openAppInfo()

    private fun load() = SettingsUiState(
        isDebugEnabled = isDebugEnabled,
        isAccessibilityOk = setupStatus.isAccessibilityEnabled(),
        isUsageAccessOk = setupStatus.isUsageAccessGranted(),
        isAutoRestoreOk = setupStatus.isAutoRestoreGranted(),
    )
}
