package com.lukeneedham.bar.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.ui.ConversationItem
import com.lukeneedham.bar.voice.ui.ConversationsPageContent
import com.lukeneedham.bar.voice.ui.ConversationsUiState

/** Rendered by CI to docs/screenshots/<position in order.txt>-ConversationsPage.png. */
@Preview
@Composable
private fun ConversationsPageScreenshot() {
    val state = ConversationsUiState(
        conversations = listOf(
            ConversationItem(4, "How far is the moon?", "2026-12-24 09:12", 6),
            ConversationItem(3, "Where does the word genie come from?", "2026-12-23 18:40", 4),
            ConversationItem(2, "What is the capital of France?", "2026-12-21 12:03", 2),
            ConversationItem(1, "Set a timer for ten minutes", "2026-12-20 07:55", 2),
        ),
    )
    AppTheme { ConversationsPageContent(state = state, onOpen = {}, onBack = {}) }
}
