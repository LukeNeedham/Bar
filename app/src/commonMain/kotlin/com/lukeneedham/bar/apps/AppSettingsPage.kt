package com.lukeneedham.bar.apps

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun AppSettingsPage(packageName: String, onBack: () -> Unit) {
    val viewModel = koinViewModel<AppSettingsViewModel>(key = packageName) { parametersOf(packageName) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AppSettingsPageContent(
        state = state,
        onNicknameAdd = viewModel::onNicknameAdd,
        onNicknameDelete = viewModel::onNicknameDelete,
        onShownChange = viewModel::onShownChange,
        onBack = onBack,
    )
}
