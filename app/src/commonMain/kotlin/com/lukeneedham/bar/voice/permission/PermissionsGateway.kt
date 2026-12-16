package com.lukeneedham.bar.voice.permission

interface PermissionsGateway {
    fun isGranted(permission: Permission): Boolean

    /** Opens the system screen where the user grants [permission]. */
    fun openSettings(permission: Permission)

    /** Opens the system's App info page of this app: the place to allow restricted settings, which Android asks for before the accessibility service can be enabled. */
    fun openAppInfo()
}
