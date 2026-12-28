package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.ui.theme.AppTheme

/** What a confirmation dialog shows: a title, what will be lost, a cancel button and a confirm button worded as the action. */
@Composable
internal fun ConfirmDialogContent(
    title: String,
    message: String,
    confirmText: String,
    cancelText: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = AppTheme.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(theme.colors.card.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BasicText(
            text = title,
            style = TextStyle(color = theme.colors.card.text, fontFamily = theme.typefaces.body, fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
        )
        BasicText(
            text = message,
            style = TextStyle(color = theme.colors.card.text, fontFamily = theme.typefaces.body, fontSize = 15.sp, lineHeight = 21.sp),
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
            DialogTextButton(text = cancelText, onClick = onCancel)
            DialogTextButton(text = confirmText, onClick = onConfirm, bold = true)
        }
    }
}

@Composable
private fun DialogTextButton(text: String, onClick: () -> Unit, bold: Boolean = false) {
    val theme = AppTheme.current
    Box(
        modifier = Modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = text,
            style = TextStyle(
                color = theme.colors.card.text,
                fontFamily = theme.typefaces.body,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            ),
        )
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        ConfirmDialogContent(
            title = "Remove Abdul Karim?",
            message = "They are taken out of the contacts of Bar. The contact in your phone is not changed.",
            confirmText = "Remove",
            cancelText = "Cancel",
            onConfirm = {},
            onCancel = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun PreviewLongText() {
    AppTheme {
        ConfirmDialogContent(
            title = "Remove Abdulrahman Mohammed Al-Karim Bin Rashid?",
            message = "They are taken out of the contacts of Bar, and the chat and call buttons for them are gone. The contact in your phone is not changed, and you can add them again at any time from the Contacts page.",
            confirmText = "Remove",
            cancelText = "Cancel",
            onConfirm = {},
            onCancel = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
