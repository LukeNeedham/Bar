package com.lukeneedham.bar

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

class AndroidSystemSettings(private val context: Context) : SystemSettings {

    override fun openAccessibility() = open(Settings.ACTION_ACCESSIBILITY_SETTINGS)

    override fun openUsageAccess() = open(Settings.ACTION_USAGE_ACCESS_SETTINGS)

    override fun openAppInfo() = open(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))

    private fun open(action: String, data: Uri? = null) {
        context.startActivity(Intent(action, data).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
