package com.lukeneedham.bar.voice.bike

/** Transient audio focus, so that the music pauses while Bike Mode listens or speaks and comes back after. */
interface AudioFocus {
    fun requestTransient()
    fun abandon()
}
