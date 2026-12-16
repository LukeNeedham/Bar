package com.lukeneedham.bar

import com.lukeneedham.bar.ui.SettingsViewModel
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsViewModelTest {

    private class FakeSetupStatus(var accessibility: Boolean, var usage: Boolean, var autoRestore: Boolean = true) : SetupStatus {
        override fun isAutoRestoreGranted() = autoRestore
        override fun isAccessibilityEnabled() = accessibility
        override fun isUsageAccessGranted() = usage
    }

    private class FakeSystemSettings : SystemSettings {
        val opened = mutableListOf<String>()
        override fun openAccessibility() { opened += "accessibility" }
        override fun openUsageAccess() { opened += "usage" }
        override fun openAppInfo() { opened += "appInfo" }
    }

    private fun viewModel(status: SetupStatus, settings: SystemSettings = FakeSystemSettings(), debug: Boolean = true) =
        SettingsViewModel(isDebugEnabled = debug, setupStatus = status, systemSettings = settings)

    @Test
    fun theStateSaysWhetherDebuggingIsOn() {
        assertEquals(true, viewModel(FakeSetupStatus(true, true), debug = true).uiState.value.isDebugEnabled)
        assertEquals(false, viewModel(FakeSetupStatus(true, true), debug = false).uiState.value.isDebugEnabled)
    }

    @Test
    fun theStateSaysWhichPermissionsAreGranted() {
        val state = viewModel(FakeSetupStatus(accessibility = true, usage = false)).uiState.value
        assertEquals(true, state.isAccessibilityOk)
        assertEquals(false, state.isUsageAccessOk)
    }

    @Test
    fun theStateSaysWhetherAccessibilityCanBeSwitchedBackOnAfterAnUpdate() {
        assertEquals(true, viewModel(FakeSetupStatus(true, true, autoRestore = true)).uiState.value.isAutoRestoreOk)
        assertEquals(false, viewModel(FakeSetupStatus(true, true, autoRestore = false)).uiState.value.isAutoRestoreOk)
    }

    @Test
    fun refreshReadsThePermissionsAgain() {
        val status = FakeSetupStatus(accessibility = false, usage = false)
        val viewModel = viewModel(status)
        status.accessibility = true
        status.usage = true
        viewModel.refresh()
        assertEquals(true, viewModel.uiState.value.isAccessibilityOk)
        assertEquals(true, viewModel.uiState.value.isUsageAccessOk)
    }

    @Test
    fun theButtonsOpenTheirSystemPages() {
        val settings = FakeSystemSettings()
        val viewModel = viewModel(FakeSetupStatus(false, false), settings)
        viewModel.onOpenAccessibility()
        viewModel.onOpenUsageAccess()
        viewModel.onOpenAppInfo()
        assertEquals(listOf("accessibility", "usage", "appInfo"), settings.opened)
    }
}
