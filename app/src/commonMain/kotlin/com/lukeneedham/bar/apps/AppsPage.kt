package com.lukeneedham.bar.apps

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun AppsPage(onOpenApp: (packageName: String) -> Unit, onBack: () -> Unit) {
    val viewModel = koinViewModel<AppsViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AppsPageContent(state = state, onOpenApp = onOpenApp, onShownChange = viewModel::onShownChange, onBack = onBack)
}
