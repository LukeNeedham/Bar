package com.lukeneedham.bar.voice.platform

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.lukeneedham.bar.voice.spotify.SpotifyApp
import com.lukeneedham.common.logger.Logger

/** Starts the Spotify app. Allowed from the background because the app may draw over other apps. */
class AndroidSpotifyApp(private val context: Context) : SpotifyApp {

    override fun launch(): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        return start(intent)
    }

    override fun open(uri: String): Boolean = start(Intent(Intent.ACTION_VIEW, Uri.parse(uri)).setPackage(packageName))

    private fun start(intent: Intent): Boolean = try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (e: Exception) {
        Logger.e("Could not start the Spotify app", e, tag = "BikeMode")
        false
    }

    private companion object {
        const val packageName = "com.spotify.music"
    }
}
