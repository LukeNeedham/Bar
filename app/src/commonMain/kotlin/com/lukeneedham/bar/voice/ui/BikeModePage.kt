package com.lukeneedham.bar.voice.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lukeneedham.bar.voice.bike.BikeModeState
import org.koin.compose.viewmodel.koinViewModel

/** The page: the black screen of Bike Mode. It leaves as soon as Bike Mode ends. No preview. */
@Composable
fun BikeModePage(onExit: () -> Unit) {
    val viewModel = koinViewModel<BikeModeViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.mode) {
        if (state.mode == BikeModeState.Inactive) onExit()
    }
    BikeModePageContent(state = state)
}
