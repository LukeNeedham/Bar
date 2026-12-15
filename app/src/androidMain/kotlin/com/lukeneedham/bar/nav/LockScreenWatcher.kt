package com.lukeneedham.bar.nav

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.os.Looper

/** Tells [onChange] whether the lock screen is showing, whenever the screen turns on or off or the device is unlocked. */
class LockScreenWatcher(private val context: Context, private val onChange: (isLocked: Boolean) -> Unit) {

    private val handler = Handler(Looper.getMainLooper())
    private var isStarted = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) = check()
    }

    val isLocked: Boolean
        get() = context.getSystemService(KeyguardManager::class.java).isKeyguardLocked

    fun start() {
        val events = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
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
    }

    /** Reports the state now, and again a moment later: the keyguard can lag behind the window that announces it. */
    fun checkSoon() {
        check()
        handler.postDelayed(::check, recheckMs)
    }

    private fun check() = onChange(isLocked)

    private companion object {
        const val recheckMs = 300L
    }
}
