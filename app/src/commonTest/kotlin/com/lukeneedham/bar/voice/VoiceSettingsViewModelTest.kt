package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.permission.Permission
import com.lukeneedham.bar.voice.permission.PermissionsGateway
import com.lukeneedham.bar.voice.spotify.RemoteResult
import com.lukeneedham.bar.voice.spotify.SpotifyAccount
import com.lukeneedham.bar.voice.spotify.SpotifyRemote
import com.lukeneedham.bar.voice.ui.VoiceSettingsViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

// Names without spaces: a test of commonTest also runs on the targets that do not allow them
@OptIn(ExperimentalCoroutinesApi::class)
class VoiceSettingsViewModelTest {

    private val scope = TestScope(UnconfinedTestDispatcher())

    private class FakePermissions(private val granted: Set<Permission>) : PermissionsGateway {
        override fun isGranted(permission: Permission) = permission in granted
        override fun openSettings(permission: Permission) = Unit
        override fun openAppInfo() = Unit
    }

    private class FakeSpotify : SpotifyAccount {
        override fun startLogin(clientId: String) = clientId.isNotBlank()
        override suspend fun isConnected() = true
    }

    private class FakeRemote : SpotifyRemote {
        var answer: RemoteResult = RemoteResult.Connected(100)
        override suspend fun connect() = answer
        override suspend fun play(uri: String) = answer
    }

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(isHeadsetConnected: Boolean = true): Pair<VoiceSettingsViewModel, BikeModeTestRig> {
        val rig = BikeModeTestRig(scope, isHeadsetConnected)
        val permissions = FakePermissions(setOf(Permission.Microphone))
        return VoiceSettingsViewModel(rig.settings, permissions, rig.controller, FakeSpotify(), FakeRemote(), FakeSpeechUsage()) to rig
    }

    @Test
    fun theStateListsEveryPermissionWithItsStatus() {
        val items = viewModel().first.uiState.value.permissions
        assertEquals(Permission.entries, items.map { it.permission })
        assertTrue(items.first { it.permission == Permission.Microphone }.isGranted)
        assertFalse(items.first { it.permission == Permission.Overlay }.isGranted)
    }

    @Test
    fun startingWithoutAHeadsetSaysSo() {
        val (viewModel, _) = viewModel(isHeadsetConnected = false)
        viewModel.onStartBikeMode()
        assertTrue(viewModel.uiState.value.isHeadsetMissing)
    }

    @Test
    fun theStateSaysWhetherSpotifyIsConnected() {
        val (viewModel, _) = viewModel()
        viewModel.refreshPermissions()
        assertTrue(viewModel.uiState.value.isSpotifyConnected)
    }

    @Test
    fun changedSettingsAreSaved() {
        val (viewModel, rig) = viewModel()
        val changed = viewModel.uiState.value.settings.copy(aliasesText = "judith = Judith")
        viewModel.onSettingsChange(changed)
        assertEquals("judith = Judith", rig.settings.value.aliasesText)
    }
}
