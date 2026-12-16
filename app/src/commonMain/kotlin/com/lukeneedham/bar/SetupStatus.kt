package com.lukeneedham.bar

/** Whether each permission the bar needs has been granted. Its implementation is the platform's. */
interface SetupStatus {
    /** The accessibility service, which draws the bar over the navigation bar. */
    fun isAccessibilityEnabled(): Boolean

    /** Usage access, which tells the bar which apps were used recently. */
    fun isUsageAccessGranted(): Boolean

    /** The permission to write secure settings, given over adb, which lets the bar switch accessibility back on after an update. */
    fun isAutoRestoreGranted(): Boolean
}
