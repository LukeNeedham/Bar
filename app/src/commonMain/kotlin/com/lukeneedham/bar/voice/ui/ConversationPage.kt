package com.lukeneedham.bar.voice.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun ConversationPage(conversationId: Long, onBack: () -> Unit) {
    val viewModel = koinViewModel<ConversationViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(conversationId) { viewModel.open(conversationId) }
    // The conversation was deleted from here: there is nothing left to show
    LaunchedEffect(state.isDeleted) { if (state.isDeleted) onBack() }

    ConversationPageContent(state = state, onDelete = viewModel::onDelete, onBack = onBack)
}
