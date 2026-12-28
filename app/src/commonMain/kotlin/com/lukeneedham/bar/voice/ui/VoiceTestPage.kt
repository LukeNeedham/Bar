package com.lukeneedham.bar.voice.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/** The page: connects to the ViewModel and the navigation, and delegates all UI. No preview. */
@Composable
fun VoiceTestPage(onBack: () -> Unit) {
    val viewModel = koinViewModel<VoiceTestViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    VoiceTestPageContent(state = state, onInputChange = viewModel::onInputChange, onTypedTextChange = viewModel::onTypedTextChange, onSendTyped = viewModel::onSendTyped,
        builderActions = CommandBuilderActions(viewModel::onBuilderWord, viewModel::onBuilderSlotTextChange, viewModel::onBuilderAddSlot, viewModel::onBuilderRemove),
        onChoose = viewModel::onChoose, onUseHints = viewModel::onUseHints,
        onCarryOut = viewModel::onCarryOut, onNarrate = viewModel::onNarrate, onMicTap = viewModel::onMicTap, onRetryRanking = viewModel::onRetryRanking,
        onProbePlayNow = viewModel::onProbePlayNow, onProbePlayLater = viewModel::onProbePlayLater, onBack = onBack)
}
