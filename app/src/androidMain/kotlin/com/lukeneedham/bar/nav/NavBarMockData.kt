package com.lukeneedham.bar.nav

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint

/** Fake apps for the previews of the bar and its parts. Not used by the app itself. */
internal object NavBarMockData {

    val maps = app("Maps", Color(0xFF4CAF50))
    val mail = app("Mail", Color(0xFFF44336))
    val music = app("Music", Color(0xFF2196F3))
    val notes = app("Notes", Color(0xFFFFC107))

    /** Four recent apps, most recent first. */
    val apps = listOf(maps, mail, music, notes)

    private fun app(label: String, color: Color): NavBarApp {
        val icon = ImageBitmap(96, 96)
        Canvas(icon).drawCircle(Offset(48f, 48f), 44f, Paint().apply { this.color = color })
        return NavBarApp("sample.$label", label, icon)
    }
}
