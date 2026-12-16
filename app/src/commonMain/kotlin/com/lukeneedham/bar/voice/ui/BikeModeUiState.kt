package com.lukeneedham.bar.voice.ui

import com.lukeneedham.bar.voice.bike.BikeModeState

/** [exitProgress] is how far the two-finger hold that leaves Bike Mode has come, from 0 to 1. */
data class BikeModeUiState(val mode: BikeModeState, val exitProgress: Float = 0f)
