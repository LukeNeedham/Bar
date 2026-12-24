package com.lukeneedham.bar.voice.models.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. [accountId] is null for a new account. */
@Composable
fun AccountPage(accountId: String?, onBack: () -> Unit) {
    val viewModel = koinViewModel<AccountViewModel>(parameters = { parametersOf(accountId) })
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                AccountEvent.Done -> onBack()
            }
        }
    }

    AccountPageContent(
        state = state,
        onBack = onBack,
        onNameChange = viewModel::onNameChange,
        onProviderChange = viewModel::onProviderChange,
        onBaseUrlChange = viewModel::onBaseUrlChange,
        onApiKeyChange = viewModel::onApiKeyChange,
        onToggleKeyShown = viewModel::onToggleKeyShown,
        onSave = viewModel::onSave,
        onDelete = viewModel::onDelete,
    )
}
