package com.lukeneedham.bar.voice.spotify

/** The Spotify app on the phone: the Web API can only play on a device, and the app is the device, so it has to be running. */
interface SpotifyApp {
    /** Starts the app, so that it shows up as a device of the account. False when it is not installed or could not be started. */
    fun launch(): Boolean

    /** Opens [uri] in the app (a `spotify:track:...:play` uri starts playing). False when it could not be opened. */
    fun open(uri: String): Boolean
}
