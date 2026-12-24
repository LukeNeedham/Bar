package com.lukeneedham.bar.voice.models.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun ModelsPage(onBack: () -> Unit, onOpenAccount: (String?) -> Unit, onOpenModel: (String?) -> Unit) {
    val viewModel = koinViewModel<ModelsViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ModelsPageContent(
        state = state,
        onBack = onBack,
        onAddAccount = { onOpenAccount(null) },
        onEditAccount = onOpenAccount,
        onAddModel = { onOpenModel(null) },
        onEditModel = onOpenModel,
        onSetActive = viewModel::onSetActive,
        onSetDictation = viewModel::onSetDictation,
    )
}
