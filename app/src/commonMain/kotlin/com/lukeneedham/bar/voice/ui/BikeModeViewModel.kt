package com.lukeneedham.bar.voice.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukeneedham.bar.voice.bike.BikeModeController
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class BikeModeViewModel(bikeMode: BikeModeController) : ViewModel() {

    val uiState: StateFlow<BikeModeUiState> = combine(bikeMode.state, bikeMode.exitProgress) { mode, progress ->
        BikeModeUiState(mode = mode, exitProgress = progress)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, BikeModeUiState(mode = bikeMode.state.value, exitProgress = bikeMode.exitProgress.value))
}
