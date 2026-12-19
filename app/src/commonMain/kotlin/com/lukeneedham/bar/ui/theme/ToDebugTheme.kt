package com.lukeneedham.bar.ui.theme

import com.lukeneedham.common.ui.DebugTheme

/** What the shared library's debug pages are drawn with, so that they match the app. The library names its colours for Material slots, the app does not: this is the one place that translates. */
fun AppThemeValues.toDebugTheme() = DebugTheme(
    background = colors.background,
    onBackground = colors.textPrimary,
    surface = colors.card,
    onSurface = colors.onCard,
    primary = colors.accent,
    onPrimary = colors.onAccent,
    outline = colors.border,
    error = colors.failed,
    warning = colors.warning,
    fontFamily = typefaces.body,
)
