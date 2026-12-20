package com.lukeneedham.bar.ui.theme

import androidx.compose.ui.graphics.Color

internal val LightColors = AppThemeValues.Colors(
    background = Color(0xFFFFFFFF),
    text = Color(0xFF1B1B1F),
    card = AppThemeValues.Colors.Card(
        background = Color(0xFFEEEEF3),
        text = Color(0xFF1B1B1F),
    ),
    accent = AppThemeValues.Colors.Accent(
        background = Color(0xFF3F51B5),
        text = Color(0xFFFFFFFF),
    ),
    border = Color(0xFF8A8A94),
    status = AppThemeValues.Colors.Status(
        failed = Color(0xFFB3261E),
        warning = Color(0xFF8D6E00),
    ),
    navBar = AppThemeValues.Colors.NavBar(
        background = Color(0xFF000000),
        content = Color(0xFFFFFFFF),
        call = Color(0xFF4CD964),
        listening = Color(0xFFFF0000),
    ),
)
