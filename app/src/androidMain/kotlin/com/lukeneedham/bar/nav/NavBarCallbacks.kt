package com.lukeneedham.bar.nav

/**
 * What a touch on the bar does. The bar is pure UI and only reports touches: haptic feedback and turning a position in the window
 * into one on the screen are the host's job ([NavBarView]).
 */
class NavBarCallbacks(
    val onCircleTap: () -> Unit = {},
    val onCircleLongPress: () -> Unit = {},
    val onCall: () -> Unit = {},
    val onMic: () -> Unit = {},
    val onApp: (NavBarApp) -> Unit = {},
    /** Long press of an app icon: the app, and the left edge of the icon in the window, in px, which the menu lines up with once the host has made it a position on the screen. */
    val onAppLongPress: (NavBarApp, Int) -> Unit = { _, _ -> },
    val onResult: (NavBarApp) -> Unit = {},
    val onResultLongPress: (NavBarApp, Int) -> Unit = { _, _ -> },
    /** A tap on the caption, which takes it away. */
    val onCaptionTap: () -> Unit = {},
)
