package com.lukeneedham.bar.voice.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.conversation_action
import com.lukeneedham.bar.generated.resources.conversation_back
import com.lukeneedham.bar.generated.resources.conversation_delete
import com.lukeneedham.bar.generated.resources.conversation_empty
import com.lukeneedham.bar.generated.resources.conversation_title
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.chat.ChatRole
import com.lukeneedham.bar.voice.ui.components.AppButton
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * All of the page's UI: one conversation read like a messaging app. The rider's lines are on the right, in the colour of the buttons;
 * the language model's words are on the left; what the app did because the model called a tool is a small line in the middle.
 */
@Composable
internal fun ConversationPageContent(
    state: ConversationUiState,
    onDelete: () -> Unit,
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
            text = stringResource(Res.string.conversation_title),
            style = TextStyle(
                color = theme.colors.text,
                fontFamily = theme.typefaces.body,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )
        if (state.messages.isEmpty()) {
            BasicText(
                text = stringResource(Res.string.conversation_empty),
                style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
            )
        }
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(state.messages, key = { it.id }) { message -> MessageBubble(message) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppButton(text = stringResource(Res.string.conversation_back), onClick = onBack)
            AppButton(text = stringResource(Res.string.conversation_delete), onClick = onDelete)
        }
    }
}

@Composable
private fun MessageBubble(message: MessageItem) {
    val theme = AppTheme.current
    when (message.role) {
        ChatRole.Action -> Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BasicText(
                text = stringResource(Res.string.conversation_action, message.text),
                style = TextStyle(
                    color = theme.colors.border,
                    fontFamily = theme.typefaces.body,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontStyle = FontStyle.Italic,
                ),
            )
        }

        ChatRole.User, ChatRole.Assistant -> {
            val isUser = message.role == ChatRole.User
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isUser) theme.colors.accent.background else theme.colors.card.background)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    SelectionContainer {
                        BasicText(
                            text = message.text,
                            style = TextStyle(
                                color = if (isUser) theme.colors.accent.text else theme.colors.card.text,
                                fontFamily = theme.typefaces.body,
                                fontSize = 16.sp,
                                lineHeight = 22.sp,
                            ),
                        )
                    }
                    BasicText(
                        text = message.timeText,
                        style = TextStyle(
                            color = if (isUser) theme.colors.accent.text else theme.colors.border,
                            fontFamily = theme.typefaces.body,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                        ),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        ConversationPageContent(
            state = ConversationUiState(
                messages = listOf(
                    MessageItem(1, ChatRole.User, "How far is the moon?", "2026-12-24 09:12"),
                    MessageItem(2, ChatRole.Assistant, "About 384 thousand kilometres, or 239 thousand miles.", "2026-12-24 09:12"),
                    MessageItem(3, ChatRole.User, "What about the sun?", "2026-12-24 09:13"),
                    MessageItem(4, ChatRole.Assistant, "About 150 million kilometres.", "2026-12-24 09:13"),
                    MessageItem(5, ChatRole.User, "Set a timer for ten minutes", "2026-12-24 09:14"),
                    MessageItem(6, ChatRole.Action, "set_timer {\"seconds\":600}", "2026-12-24 09:14"),
                ),
            ),
            onDelete = {},
            onBack = {},
        )
    }
}

@Preview
@Composable
private fun PreviewEmpty() {
    AppTheme { ConversationPageContent(state = ConversationUiState(), onDelete = {}, onBack = {}) }
}
