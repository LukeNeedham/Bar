package com.lukeneedham.bar.nav

import android.graphics.drawable.GradientDrawable

/** Fake apps for the previews of the bar and its parts. Not used by the app itself. */
internal object NavBarMockData {

    val maps = app("Maps", 0xFF4CAF50.toInt())
    val mail = app("Mail", 0xFFF44336.toInt())
    val music = app("Music", 0xFF2196F3.toInt())

    /** Three recent apps, most recent first. */
    val apps = listOf(maps, mail, music)

    private fun app(label: String, color: Int) = RecentApps.App(
        packageName = "sample.$label",
        label = label,
        icon = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(color) },
    )
}
