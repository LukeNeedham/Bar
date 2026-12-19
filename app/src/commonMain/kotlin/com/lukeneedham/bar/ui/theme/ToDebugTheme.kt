package com.lukeneedham.bar.ui.theme

import com.lukeneedham.common.ui.DebugTheme

/** What the shared library's debug pages are drawn with, so that they match the app. The library names its colours for Material slots, the app does not: this is the one place that translates. */
fun AppThemeValues.toDebugTheme() = DebugTheme(
    background = background,
    onBackground = textPrimary,
    surface = card,
    onSurface = onCard,
    primary = accent,
    onPrimary = onAccent,
    outline = border,
    error = failed,
    warning = warning,
    fontFamily = fontFamily,
)
