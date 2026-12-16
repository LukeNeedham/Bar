package com.lukeneedham.bar.nav

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import com.lukeneedham.bar.voice.platform.SignalAccessibilityService
import com.lukeneedham.common.logger.Logger

/**
 * Switches the accessibility services of the app (the bar, and the one for Signal voice messages) back on, which Android turns
 * off on every install. It only works once the permission to write secure settings has been granted over adb, which is
 * the user's choice: `adb shell pm grant com.lukeneedham.bar android.permission.WRITE_SECURE_SETTINGS`.
 */
object AccessibilityRestorer {

    fun canRestore(context: Context): Boolean =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED

    /** Adds the services to the enabled ones, leaving the other apps' services as they are. Returns whether it changed anything. */
    fun restore(context: Context): Boolean {
        if (!canRestore(context)) return false
        val resolver = context.contentResolver
        val ours = listOf(BarAccessibilityService::class.java, SignalAccessibilityService::class.java)
            .map { ComponentName(context, it).flattenToString() }
        val current = Settings.Secure.getString(resolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?.split(':')?.filter { it.isNotBlank() }.orEmpty()
        val missing = ours.filter { service -> current.none { ComponentName.unflattenFromString(it) == ComponentName.unflattenFromString(service) } }
        if (missing.isEmpty()) return false
        return try {
            Settings.Secure.putString(resolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, (current + missing).joinToString(":"))
            Settings.Secure.putInt(resolver, Settings.Secure.ACCESSIBILITY_ENABLED, 1)
            Logger.i("accessibility services switched back on: $missing", tag = "Accessibility")
            true
        } catch (e: SecurityException) {
            Logger.w("cannot switch accessibility services on", e, tag = "Accessibility")
            false
        }
    }
}
