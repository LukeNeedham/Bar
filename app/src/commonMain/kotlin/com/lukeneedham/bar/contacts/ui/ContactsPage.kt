package com.lukeneedham.bar.contacts.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun ContactsPage(onBack: () -> Unit) {
    val viewModel = koinViewModel<ContactsViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ContactsPageContent(
        state = state,
        onBack = onBack,
        onAddContact = viewModel::onAddContact,
        onAppChange = viewModel::onAppChange,
        onChat = viewModel::onChat,
        onCall = viewModel::onCall,
        onRemove = viewModel::onRemove,
    )
}
