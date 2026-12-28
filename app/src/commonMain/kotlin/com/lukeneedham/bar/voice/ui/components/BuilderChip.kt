package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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

/** A word of the command builder: one that can be added (plain) or one that was added already ([isAdded], filled; tapping it takes it out). */
@Composable
internal fun BuilderChip(text: String, isAdded: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    Box(
        modifier = modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isAdded) theme.colors.accent.background else theme.colors.card.background)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = text,
            style = TextStyle(
                color = if (isAdded) theme.colors.accent.text else theme.colors.card.text,
                fontFamily = theme.typefaces.body,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { BuilderChip(text = "play", isAdded = false, onClick = {}) }
}

@Preview
@Composable
private fun PreviewAdded() {
    AppTheme { BuilderChip(text = "play", isAdded = true, onClick = {}) }
}

@Preview
@Composable
private fun PreviewLong() {
    AppTheme { BuilderChip(text = "what time do you have right now", isAdded = false, onClick = {}) }
}
