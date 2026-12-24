package com.lukeneedham.bar.voice.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.conversations_back
import com.lukeneedham.bar.generated.resources.conversations_count
import com.lukeneedham.bar.generated.resources.conversations_empty
import com.lukeneedham.bar.generated.resources.conversations_help
import com.lukeneedham.bar.generated.resources.conversations_title
import com.lukeneedham.bar.generated.resources.conversations_untitled
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.ui.components.AppButton
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** All of the page's UI: the conversations with the language model, the one that moved last first; tap one to read it. */
@Composable
internal fun ConversationsPageContent(
    state: ConversationsUiState,
    onOpen: (Long) -> Unit,
    onBack: () -> Unit,
) {
    val theme = AppTheme.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.colors.background)
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BasicText(
            text = stringResource(Res.string.conversations_title),
            style = TextStyle(
                color = theme.colors.text,
                fontFamily = theme.typefaces.body,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )
        BasicText(
            text = stringResource(if (state.conversations.isEmpty()) Res.string.conversations_empty else Res.string.conversations_help),
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(state.conversations, key = { it.id }) { conversation ->
                ConversationCard(conversation = conversation, onClick = { onOpen(conversation.id) })
            }
        }
        AppButton(text = stringResource(Res.string.conversations_back), onClick = onBack)
    }
}

@Composable
private fun ConversationCard(conversation: ConversationItem, onClick: () -> Unit) {
    val theme = AppTheme.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.colors.card.background)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        BasicText(
            text = conversation.title.ifEmpty { stringResource(Res.string.conversations_untitled) },
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                color = theme.colors.card.text,
                fontFamily = theme.typefaces.body,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
        BasicText(
            text = "${conversation.lastText} · ${stringResource(Res.string.conversations_count, conversation.messageCount)}",
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        ConversationsPageContent(
            state = ConversationsUiState(
                conversations = listOf(
                    ConversationItem(3, "How far is the moon?", "2026-12-24 09:12", 6),
                    ConversationItem(2, "What is the capital of France?", "2026-12-23 18:40", 2),
                    ConversationItem(1, "", "2026-12-20 07:55", 1),
                ),
            ),
            onOpen = {},
            onBack = {},
        )
    }
}

@Preview
@Composable
private fun PreviewEmpty() {
    AppTheme { ConversationsPageContent(state = ConversationsUiState(), onOpen = {}, onBack = {}) }
}
