package com.lukeneedham.bar.ui.theme

import androidx.compose.ui.graphics.Color

internal val DarkColors = AppThemeValues.Colors(
    background = Color(0xFF121214),
    text = Color(0xFFE4E1E6),
    card = AppThemeValues.Colors.Card(
        background = Color(0xFF1F1F24),
        text = Color(0xFFE4E1E6),
    ),
    accent = AppThemeValues.Colors.Accent(
        background = Color(0xFFBAC3FF),
        text = Color(0xFF1B2278),
    ),
    border = Color(0xFF8E8E98),
    status = AppThemeValues.Colors.Status(
        failed = Color(0xFFF2B8B5),
        warning = Color(0xFFE6C34A),
    ),
    navBar = AppThemeValues.Colors.NavBar(
        background = Color(0xFF000000),
        content = Color(0xFFFFFFFF),
        call = Color(0xFF4CD964),
        listening = Color(0xFFFF0000),
    ),
)
