package com.lukeneedham.bar.ui.theme

import com.lukeneedham.common.ui.DebugTheme

/** What the shared library's debug pages are drawn with, so that they match the app. The library names its colours for Material slots, the app does not: this is the one place that translates. */
fun AppThemeValues.toDebugTheme() = DebugTheme(
    background = colors.background,
    onBackground = colors.text,
    surface = colors.card.background,
    onSurface = colors.card.text,
    primary = colors.accent.background,
    onPrimary = colors.accent.text,
    outline = colors.border,
    error = colors.status.failed,
    warning = colors.status.warning,
    fontFamily = typefaces.body,
)
