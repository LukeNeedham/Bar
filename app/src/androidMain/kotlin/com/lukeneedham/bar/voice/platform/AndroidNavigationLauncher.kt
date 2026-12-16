package com.lukeneedham.bar.voice.platform

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.lukeneedham.bar.voice.bike.NavigationLauncher
import com.lukeneedham.common.logger.Logger

class AndroidNavigationLauncher(private val context: Context) : NavigationLauncher {

    override fun navigate(destination: String): Boolean {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=${Uri.encode(destination)}&mode=b"))
            .setPackage(mapsPackage)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            true
        } catch (e: ActivityNotFoundException) {
            Logger.e("Google Maps is not installed", e, tag = "BikeMode")
            false
        }
    }

    private companion object {
        const val mapsPackage = "com.google.android.apps.maps"
    }
}
