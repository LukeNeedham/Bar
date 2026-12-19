package com.lukeneedham.bar.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

/** Every colour and typeface the app uses. Read them with `AppTheme.current`. No text styles: each composable sets its own size. */
@Immutable
data class AppThemeValues(
    val background: Color,
    val textPrimary: Color,
    val card: Color,
    val onCard: Color,
    val accent: Color,
    val onAccent: Color,
    val border: Color,
    val failed: Color,
    val warning: Color,
    /** The navigation bar is black with white icons in light and dark alike. */
    val navBar: Color,
    val onNavBar: Color,
    /** The call button, and the circle while the microphone is open. */
    val navBarCall: Color,
    val navBarListening: Color,
    val fontFamily: FontFamily,
)

internal val LightAppThemeValues = AppThemeValues(
    background = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF1B1B1F),
    card = Color(0xFFEEEEF3),
    onCard = Color(0xFF1B1B1F),
    accent = Color(0xFF3F51B5),
    onAccent = Color(0xFFFFFFFF),
    border = Color(0xFF8A8A94),
    failed = Color(0xFFB3261E),
    warning = Color(0xFF8D6E00),
    navBar = Color(0xFF000000),
    onNavBar = Color(0xFFFFFFFF),
    navBarCall = Color(0xFF4CD964),
    navBarListening = Color(0xFFFF0000),
    fontFamily = FontFamily.Default,
)

internal val DarkAppThemeValues = AppThemeValues(
    background = Color(0xFF121214),
    textPrimary = Color(0xFFE4E1E6),
    card = Color(0xFF1F1F24),
    onCard = Color(0xFFE4E1E6),
    accent = Color(0xFFBAC3FF),
    onAccent = Color(0xFF1B2278),
    border = Color(0xFF8E8E98),
    failed = Color(0xFFF2B8B5),
    warning = Color(0xFFE6C34A),
    navBar = Color(0xFF000000),
    onNavBar = Color(0xFFFFFFFF),
    navBarCall = Color(0xFF4CD964),
    navBarListening = Color(0xFFFF0000),
    fontFamily = FontFamily.Default,
)
