package com.lukeneedham.bar.voice.platform

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.lukeneedham.bar.voice.whisper.NetworkStatus

class AndroidNetworkStatus(context: Context) : NetworkStatus {

    private val manager = context.getSystemService(ConnectivityManager::class.java)

    override fun isOnline(): Boolean {
        val network = manager?.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
