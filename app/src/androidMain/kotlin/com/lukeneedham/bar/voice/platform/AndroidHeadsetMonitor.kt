package com.lukeneedham.bar.voice.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import com.lukeneedham.bar.voice.bike.HeadsetMonitor
import com.lukeneedham.common.logger.Logger

/** Unplugging a wired or USB-C headset is reported twice (the audio device callback and the plug broadcast): the caller must be idempotent. */
class AndroidHeadsetMonitor(private val context: Context) : HeadsetMonitor {

    private val audioManager = context.getSystemService(AudioManager::class.java)
    private var callback: AudioDeviceCallback? = null
    private var receiver: BroadcastReceiver? = null

    override fun isConnected(): Boolean =
        audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).any { it.isWiredHeadset() }

    override fun start(onUnplugged: () -> Unit) {
        stop()
        val deviceCallback = object : AudioDeviceCallback() {
            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) {
                if (removedDevices.any { it.isWiredHeadset() }) {
                    Logger.i("Headset unplugged (audio device)", tag = "BikeMode")
                    onUnplugged()
                }
            }
        }
        audioManager.registerAudioDeviceCallback(deviceCallback, Handler(Looper.getMainLooper()))
        callback = deviceCallback

        val plugReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                // The broadcast is sticky: the state at the time of registering is not an unplug
                if (isInitialStickyBroadcast) return
                if (intent?.getIntExtra("state", -1) == 0) {
                    Logger.i("Headset unplugged (plug broadcast)", tag = "BikeMode")
                    onUnplugged()
                }
            }
        }
        val filter = IntentFilter(Intent.ACTION_HEADSET_PLUG)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(plugReceiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            context.registerReceiver(plugReceiver, filter)
        }
        receiver = plugReceiver
    }

    override fun stop() {
        callback?.let { audioManager.unregisterAudioDeviceCallback(it) }
        callback = null
        receiver?.let { context.unregisterReceiver(it) }
        receiver = null
    }

    private fun AudioDeviceInfo.isWiredHeadset(): Boolean =
        type == AudioDeviceInfo.TYPE_USB_HEADSET ||
            type == AudioDeviceInfo.TYPE_USB_DEVICE ||
            type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
            type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES
}
