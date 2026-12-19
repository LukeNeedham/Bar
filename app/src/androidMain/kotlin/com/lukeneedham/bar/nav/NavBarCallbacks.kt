package com.lukeneedham.bar.nav

/** What a touch on the bar does. */
class NavBarCallbacks(
    val onCircleTap: () -> Unit = {},
    val onCircleLongPress: () -> Unit = {},
    val onCall: () -> Unit = {},
    val onApp: (RecentApps.App) -> Unit = {},
    /** Long press of an app icon: the app, and the left edge of the icon on screen, which the menu lines up with. */
    val onAppLongPress: (RecentApps.App, Int) -> Unit = { _, _ -> },
    val onResult: (RecentApps.App) -> Unit = {},
    val onResultLongPress: (RecentApps.App, Int) -> Unit = { _, _ -> },
)
