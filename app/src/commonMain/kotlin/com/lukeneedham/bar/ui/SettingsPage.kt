package com.lukeneedham.bar.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun SettingsPage(onOpenDebug: () -> Unit, onOpenVoiceSettings: () -> Unit, onOpenModels: () -> Unit, onOpenSpotify: () -> Unit, onOpenNicknames: () -> Unit, onOpenContacts: () -> Unit) {
    val viewModel = koinViewModel<SettingsViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // The permissions are granted on the system's pages, so they are read again on every return here
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }
    SettingsPageContent(
        state = state,
        onOpenAccessibility = viewModel::onOpenAccessibility,
        onOpenUsageAccess = viewModel::onOpenUsageAccess,
        onOpenAppInfo = viewModel::onOpenAppInfo,
        onOpenVoiceSettings = onOpenVoiceSettings,
        onOpenModels = onOpenModels,
        onOpenSpotify = onOpenSpotify,
        onOpenNicknames = onOpenNicknames,
        onOpenContacts = onOpenContacts,
        onOpenDebug = onOpenDebug,
    )
}
