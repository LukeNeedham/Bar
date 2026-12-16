package com.lukeneedham.bar.voice.bike

/** Watches the wired USB-C headset. Unplugging it is what ends Bike Mode. */
interface HeadsetMonitor {
    fun isConnected(): Boolean
    fun start(onUnplugged: () -> Unit)
    fun stop()
}
