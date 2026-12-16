package com.lukeneedham.bar.nav

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import com.lukeneedham.common.logger.Logger

/**
 * After an update, switches the accessibility services back on. The system can still be switching them off while this runs, so it
 * tries again a few seconds later.
 */
class PackageReplacedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        Logger.i("updated; can restore accessibility: ${AccessibilityRestorer.canRestore(context)}", tag = "Accessibility")
        if (!AccessibilityRestorer.canRestore(context)) return
        AccessibilityRestorer.restore(context)
        val pending = goAsync()
        val handler = Handler(Looper.getMainLooper())
        RETRY_DELAYS_MS.forEachIndexed { index, delay ->
            handler.postDelayed({
                AccessibilityRestorer.restore(context)
                if (index == RETRY_DELAYS_MS.lastIndex) pending.finish()
            }, delay)
        }
    }

    private companion object {
        val RETRY_DELAYS_MS = listOf(3_000L, 8_000L)
    }
}
