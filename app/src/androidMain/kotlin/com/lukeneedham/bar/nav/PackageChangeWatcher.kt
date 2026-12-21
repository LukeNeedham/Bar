package com.lukeneedham.bar.nav

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.os.Looper

/**
 * Tells [onChange] when an app has been installed, updated, removed or changed. An update sends several of these in a row, so they
 * are gathered: [onChange] runs once, a moment after the last one.
 */
class PackageChangeWatcher(private val context: Context, private val onChange: () -> Unit) {

    private val handler = Handler(Looper.getMainLooper())
    private var isStarted = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            handler.removeCallbacks(notify)
            handler.postDelayed(notify, gatherMs)
        }
    }

    private val notify = Runnable { onChange() }

    fun start() {
        if (isStarted) return
        val events = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, events, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(receiver, events)
        }
        isStarted = true
    }

    fun stop() {
        if (isStarted) context.unregisterReceiver(receiver)
        isStarted = false
        handler.removeCallbacks(notify)
    }

    private companion object {
        const val gatherMs = 500L
    }
}
