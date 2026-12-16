package com.lukeneedham.bar.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.nicknames.ui.NicknameItem
import com.lukeneedham.bar.nicknames.ui.NicknamesPageContent
import com.lukeneedham.bar.nicknames.ui.NicknamesUiState
import com.lukeneedham.bar.ui.theme.AppTheme

/** Rendered by CI to docs/screenshots/<position in order.txt>-NicknamesPage.png. */
@Preview
@Composable
private fun NicknamesPageScreenshot() {
    val state = NicknamesUiState(
        apps = listOf(
            NicknameItem("camera", "Camera", null, "photo, pics"),
            NicknameItem("mail", "Mail", null, ""),
            NicknameItem("maps", "Maps", null, "nav, directions"),
            NicknameItem("music", "Music", null, "tunes"),
            NicknameItem("signal", "Signal", null, "chat"),
        ),
    )
    AppTheme { NicknamesPageContent(state = state, onBack = {}, onNicknamesChange = { _, _ -> }) }
}
