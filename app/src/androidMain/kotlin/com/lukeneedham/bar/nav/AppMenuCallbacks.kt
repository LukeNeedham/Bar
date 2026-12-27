package com.lukeneedham.bar.nav

/** What a tap on the app menu does. The menu is pure UI and only reports taps: haptic feedback and the actions are the host's job ([AppMenuView]). */
class AppMenuCallbacks(
    val onOpen: () -> Unit = {},
    val onAppInfo: () -> Unit = {},
    val onAppSettings: () -> Unit = {},
    val onForceStop: () -> Unit = {},
    val onUninstall: () -> Unit = {},
)
