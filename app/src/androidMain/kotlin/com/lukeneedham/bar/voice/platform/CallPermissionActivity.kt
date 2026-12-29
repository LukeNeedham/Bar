package com.lukeneedham.bar.voice.platform

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle

/**
 * Asks for the permissions that a call needs (the contacts, to find the call entry of the person, and phone calls, which Signal's call screen
 * requires of the app that starts it), when the first call finds them missing. It has no screen of its own and closes once the user has
 * answered; the next call then starts.
 */
class CallPermissionActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val missing = intent.getStringArrayExtra(permissionsExtra).orEmpty()
            .filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isEmpty() || savedInstanceState != null) {
            finish()
            return
        }
        requestPermissions(missing.toTypedArray(), requestCode)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        finish()
    }

    companion object {
        private const val requestCode = 1
        private const val permissionsExtra = "permissions"

        fun launch(context: Context, permissions: List<String>) {
            context.startActivity(
                Intent(context, CallPermissionActivity::class.java)
                    .putExtra(permissionsExtra, permissions.toTypedArray())
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
}
