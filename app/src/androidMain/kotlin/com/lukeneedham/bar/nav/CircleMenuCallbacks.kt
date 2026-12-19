package com.lukeneedham.bar.nav

/** What a tap on the circle's menu does. The menu is pure UI and only reports taps: haptic feedback and the actions are the host's job ([CircleMenuView]). */
class CircleMenuCallbacks(
    val onSpeak: () -> Unit = {},
    val onTasks: () -> Unit = {},
)
