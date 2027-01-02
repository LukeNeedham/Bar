package com.lukeneedham.bar.voice.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun SpotifySettingsPage(onOpenMusic: () -> Unit, onBack: () -> Unit) {
    val viewModel = koinViewModel<SpotifySettingsViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // The sign in is done in the browser, which comes back here
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }
    SpotifySettingsPageContent(
        state = state,
        onClientIdChange = viewModel::onClientIdChange,
        onConnect = viewModel::onConnect,
        onAllowNow = viewModel::onAllowNow,
        onAllowLater = viewModel::onAllowLater,
        onOpenMusic = onOpenMusic,
        onBack = onBack,
    )
}
