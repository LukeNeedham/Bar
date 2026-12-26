package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.ui.theme.AppTheme

/** The title of a section of a page. */
@Composable
internal fun SectionHeading(text: String, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    BasicText(
        text = text,
        modifier = modifier.padding(top = 8.dp),
        style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium),
    )
}

@Preview
@Composable
private fun Preview() {
    AppTheme { SectionHeading("Accounts") }
}

@Preview
@Composable
private fun PreviewLong() {
    AppTheme { SectionHeading("What is used for each job, and what it costs when it runs for a long time") }
}
