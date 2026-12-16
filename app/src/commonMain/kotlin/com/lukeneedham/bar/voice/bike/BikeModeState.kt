package com.lukeneedham.bar.voice.bike

/** Where Bike Mode is. [Inactive] is the normal phone; every other state keeps the screen on, black and touch-proof. */
enum class BikeModeState {
    Inactive,
    IdleMusic,
    Recording,
    Processing,
    ExecutingAction,
}
