package com.lukeneedham.bar.voice.models.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. [modelId] is the model whose settings it shows. */
@Composable
fun ModelPage(modelId: String, onBack: () -> Unit) {
    val viewModel = koinViewModel<ModelViewModel>(parameters = { parametersOf(modelId) })
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                ModelEvent.Done -> onBack()
            }
        }
    }

    ModelPageContent(
        state = state,
        onBack = onBack,
        onModelNameChange = viewModel::onModelNameChange,
        onVoiceNameChange = viewModel::onVoiceNameChange,
        onSampleTextChange = viewModel::onSampleTextChange,
        onSample = viewModel::onSample,
        onSave = viewModel::onSave,
    )
}
