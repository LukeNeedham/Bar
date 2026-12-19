package com.lukeneedham.bar.nicknames.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun NicknamesPage(focusPackage: String?, onBack: () -> Unit) {
    val viewModel = koinViewModel<NicknamesViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    NicknamesPageContent(
        state = state,
        focusPackage = focusPackage,
        onBack = onBack,
        onNicknamesChange = viewModel::onNicknamesChange,
    )
}
