package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.ui.theme.AppTheme

/** The top line of a page: the back arrow and the [title]. */
@Composable
internal fun PageTitleBar(title: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        BackIconButton(onClick = onBack)
        BasicText(
            text = title,
            style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold),
        )
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { PageTitleBar(title = "Models", onBack = {}) }
}

@Preview
@Composable
private fun PreviewLongTitle() {
    AppTheme { PageTitleBar(title = "OpenAI account with a very long name that wraps", onBack = {}) }
}
