package com.lukeneedham.bar.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.apps.AppItem
import com.lukeneedham.bar.apps.AppsPageContent
import com.lukeneedham.bar.apps.AppsUiState
import com.lukeneedham.bar.ui.theme.AppTheme

/** Rendered by CI to docs/screenshots/<position in order.txt>-AppsPage.png. */
@Preview
@Composable
private fun AppsPageScreenshot() {
    val state = AppsUiState(
        apps = listOf(
            AppItem("camera", "Camera", null, "photo, pics"),
            AppItem("mail", "Mail", null, ""),
            AppItem("maps", "Maps", null, "nav, directions"),
            AppItem("music", "Music", null, "tunes", isHidden = true),
            AppItem("signal", "Signal", null, "chat"),
        ),
    )
    AppTheme { AppsPageContent(state = state, onOpenApp = {}, onShownChange = { _, _ -> }, onBack = {}) }
}
