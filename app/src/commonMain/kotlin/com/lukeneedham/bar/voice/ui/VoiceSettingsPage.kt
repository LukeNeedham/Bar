package com.lukeneedham.bar.voice.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import org.koin.compose.viewmodel.koinViewModel

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun VoiceSettingsPage(onOpenBikeMode: () -> Unit, onOpenCommands: () -> Unit, onOpenVoiceTest: () -> Unit, onOpenNotes: () -> Unit, onOpenConversations: () -> Unit) {
    val viewModel = koinViewModel<VoiceSettingsViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                VoiceSettingsEvent.OpenBikeMode -> onOpenBikeMode()
            }
        }
    }
    // The permissions are granted in other screens: look again while this page is open
    LaunchedEffect(viewModel) {
        while (true) {
            viewModel.refreshPermissions()
            delay(1000)
        }
    }

    VoiceSettingsPageContent(
        state = state,
        onOpenCommands = onOpenCommands,
        onOpenVoiceTest = onOpenVoiceTest,
        onOpenNotes = onOpenNotes,
        onOpenConversations = onOpenConversations,
        onStartBikeMode = viewModel::onStartBikeMode,
        onGrant = viewModel::onGrant,
        onOpenAppInfo = viewModel::onOpenAppInfo,
        onConnectSpotify = viewModel::onConnectSpotify,
        onAllowSpotifyNow = viewModel::onAllowSpotifyNow,
        onAllowSpotifyLater = viewModel::onAllowSpotifyLater,
        onSettingsChange = viewModel::onSettingsChange,
        onResetUsage = viewModel::onResetUsage,
    )
}
