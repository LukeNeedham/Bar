package com.lukeneedham.bar.voice

import com.lukeneedham.bar.voice.spotify.RemoteResult
import com.lukeneedham.bar.voice.spotify.SpotifyAccount
import com.lukeneedham.bar.voice.spotify.SpotifyRemote
import com.lukeneedham.bar.voice.taste.FakeTasteSource
import com.lukeneedham.bar.voice.ui.SpotifyProbePhase
import com.lukeneedham.bar.voice.ui.SpotifySettingsViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

// Names without spaces: a test of commonTest also runs on the targets that do not allow them
@OptIn(ExperimentalCoroutinesApi::class)
class SpotifySettingsViewModelTest {

    private class FakeAccount : SpotifyAccount {
        val logins = mutableListOf<String>()
        override fun startLogin(clientId: String): Boolean {
            logins += clientId
            return clientId.isNotBlank()
        }

        override suspend fun isConnected() = true
    }

    private class FakeRemote : SpotifyRemote {
        var answer: RemoteResult = RemoteResult.Connected(100)
        var connects = 0
        override suspend fun connect(): RemoteResult {
            connects++
            return answer
        }

        override suspend fun play(uri: String) = answer
    }

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.viewModel(remote: FakeRemote = FakeRemote(), account: FakeAccount = FakeAccount()): Pair<SpotifySettingsViewModel, BikeModeTestRig> {
        val rig = BikeModeTestRig(backgroundScope)
        return SpotifySettingsViewModel(rig.settings, account, remote, FakeTasteSource()) to rig
    }

    @Test
    fun theClientIdIsLoadedAndOnlyItIsSavedWhenItChanges() = runTest {
        val (viewModel, rig) = viewModel()
        rig.settings.value = rig.settings.value.copy(aliasesText = "judith = Judith", spotifyClientId = "old")
        settle()
        viewModel.onClientIdChange("new")
        settle()

        assertEquals("new", viewModel.uiState.value.clientId)
        assertEquals("new", rig.settings.value.spotifyClientId)
        assertEquals("judith = Judith", rig.settings.value.aliasesText)
    }

    @Test
    fun refreshSaysWhetherTheSearchSignInIsConnected() = runTest {
        val (viewModel, _) = viewModel()
        viewModel.refresh()
        settle()
        assertTrue(viewModel.uiState.value.isConnected)
    }

    @Test
    fun connectStartsTheSignInWithTheClientId() = runTest {
        val account = FakeAccount()
        val (viewModel, _) = viewModel(account = account)
        viewModel.onClientIdChange("abc")
        settle()
        viewModel.onConnect()
        assertEquals(listOf("abc"), account.logins)
    }

    @Test
    fun allowNowConnectsToSpotifyAndShowsTheResult() = runTest {
        val remote = FakeRemote()
        val (viewModel, _) = viewModel(remote)

        viewModel.onAllowNow()
        settle()

        assertEquals(1, remote.connects)
        assertEquals(SpotifyProbePhase.Idle, viewModel.uiState.value.remote.phase)
        assertEquals(RemoteResult.Connected(100), viewModel.uiState.value.remote.result)
    }

    @Test
    fun allowCanShowThatSpotifyHasNotAllowedBarYet() = runTest {
        val remote = FakeRemote().also { it.answer = RemoteResult.Failed("connect", "UserNotAuthorizedException", "Not authorized") }
        val (viewModel, _) = viewModel(remote)

        viewModel.onAllowNow()
        settle()

        val result = viewModel.uiState.value.remote.result
        assertTrue(result is RemoteResult.Failed && result.isNotAllowed)
    }

    @Test
    fun allowLaterCountsDownTenSecondsBeforeItConnects() = runTest {
        val remote = FakeRemote()
        val (viewModel, _) = viewModel(remote)

        viewModel.onAllowLater()
        runCurrent()
        assertEquals(SpotifyProbePhase.Waiting, viewModel.uiState.value.remote.phase)
        assertEquals(10, viewModel.uiState.value.remote.secondsLeft)
        assertEquals(0, remote.connects)

        settle()

        assertEquals(1, remote.connects)
    }
}
