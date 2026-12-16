package com.lukeneedham.bar.voice.bike

interface NavigationLauncher {
    /** Starts bicycling directions to [destination]. False when there is no maps app. */
    fun navigate(destination: String): Boolean
}
