package com.lukeneedham.bar.voice.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun MusicTastePage(onBack: () -> Unit) {
    val viewModel = koinViewModel<MusicTasteViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MusicTastePageContent(state = state, onRefresh = viewModel::onRefresh, onBack = onBack)
}
