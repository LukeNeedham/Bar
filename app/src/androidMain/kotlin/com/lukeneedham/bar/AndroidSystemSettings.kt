package com.lukeneedham.bar

import android.content.Context
import android.content.Intent
import android.provider.Settings

class AndroidSystemSettings(private val context: Context) : SystemSettings {

    override fun openAccessibility() = open(Settings.ACTION_ACCESSIBILITY_SETTINGS)

    override fun openUsageAccess() = open(Settings.ACTION_USAGE_ACCESS_SETTINGS)

    private fun open(action: String) {
        context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
