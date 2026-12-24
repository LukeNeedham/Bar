package com.lukeneedham.bar.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.chat.ChatRole
import com.lukeneedham.bar.voice.ui.ConversationPageContent
import com.lukeneedham.bar.voice.ui.ConversationUiState
import com.lukeneedham.bar.voice.ui.MessageItem

/** Rendered by CI to docs/screenshots/<position in order.txt>-ConversationPage.png. */
@Preview
@Composable
private fun ConversationPageScreenshot() {
    val state = ConversationUiState(
        messages = listOf(
            MessageItem(1, ChatRole.User, "How far is the moon?", "2026-12-24 09:12"),
            MessageItem(2, ChatRole.Assistant, "About 384 thousand kilometres, or 239 thousand miles.", "2026-12-24 09:12"),
            MessageItem(3, ChatRole.User, "What about the sun?", "2026-12-24 09:13"),
            MessageItem(4, ChatRole.Assistant, "About 150 million kilometres, roughly 390 times further than the moon.", "2026-12-24 09:13"),
            MessageItem(5, ChatRole.User, "Set a timer for ten minutes", "2026-12-24 09:14"),
            MessageItem(6, ChatRole.Action, "set_timer {\"seconds\":600}", "2026-12-24 09:14"),
        ),
    )
    AppTheme { ConversationPageContent(state = state, onDelete = {}, onBack = {}) }
}
