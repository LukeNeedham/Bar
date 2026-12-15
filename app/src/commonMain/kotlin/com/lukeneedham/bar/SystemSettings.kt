package com.lukeneedham.bar

/** The system pages where the user grants what the bar needs. Its implementation is the platform's. */
interface SystemSettings {
    fun openAccessibility()

    fun openUsageAccess()

    /** The app info page, where "Allow restricted settings" lifts the lock on the accessibility switch of a sideloaded app. */
    fun openAppInfo()
}
