package com.lukeneedham.bar.voice.platform

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import com.lukeneedham.bar.voice.permission.Permission
import com.lukeneedham.bar.voice.permission.PermissionsGateway
import com.lukeneedham.common.logger.Logger

class AndroidPermissionsGateway(private val context: Context) : PermissionsGateway {

    override fun isGranted(permission: Permission): Boolean = when (permission) {
        Permission.Microphone ->
            context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

        Permission.NotificationAccess -> secureSetting("enabled_notification_listeners").contains(context.packageName)
        Permission.Accessibility -> {
            val service = ComponentName(context, SignalAccessibilityService::class.java)
            val enabled = secureSetting(Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            enabled.contains(service.flattenToString()) || enabled.contains(service.flattenToShortString())
        }

        Permission.Overlay -> Settings.canDrawOverlays(context)
        Permission.Battery ->
            context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName)
    }

    override fun openSettings(permission: Permission) {
        val packageUri = Uri.parse("package:${context.packageName}")
        val intent = when (permission) {
            Permission.Microphone -> Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri)
            Permission.NotificationAccess -> Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            Permission.Accessibility -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            Permission.Overlay -> Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, packageUri)
            Permission.Battery -> Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, packageUri)
        }
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            Logger.e("Could not open the settings of $permission", e, tag = "BikeMode")
        }
    }

    override fun openAppInfo() = openSettings(Permission.Microphone)

    private fun secureSetting(name: String): String = Settings.Secure.getString(context.contentResolver, name).orEmpty()
}
