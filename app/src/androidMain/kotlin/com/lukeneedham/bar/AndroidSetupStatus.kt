package com.lukeneedham.bar

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import com.lukeneedham.bar.nav.AccessibilityRestorer
import com.lukeneedham.bar.nav.BarAccessibilityService
import com.lukeneedham.bar.nav.UsageAccess

class AndroidSetupStatus(private val context: Context) : SetupStatus {

    override fun isAccessibilityEnabled(): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ) ?: return false
        val service = ComponentName(context, BarAccessibilityService::class.java)
        return enabled.split(':').any { ComponentName.unflattenFromString(it) == service }
    }

    override fun isUsageAccessGranted(): Boolean = UsageAccess.isGranted(context)

    override fun isAutoRestoreGranted(): Boolean = AccessibilityRestorer.canRestore(context)
}
