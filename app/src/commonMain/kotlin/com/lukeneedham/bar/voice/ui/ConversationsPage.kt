package com.lukeneedham.bar.voice.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun ConversationsPage(onOpen: (Long) -> Unit, onBack: () -> Unit) {
    val viewModel = koinViewModel<ConversationsViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ConversationsPageContent(state = state, onOpen = onOpen, onBack = onBack)
}
