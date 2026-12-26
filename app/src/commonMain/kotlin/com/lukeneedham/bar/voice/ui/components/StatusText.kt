package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.ui.theme.AppTheme

/** One line saying what the page is doing. */
@Composable
internal fun StatusText(text: String, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    BasicText(
        text = text,
        modifier = modifier,
        style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 15.sp, lineHeight = 20.sp),
    )
}

@Preview
@Composable
private fun Preview() {
    AppTheme { StatusText("Listening…") }
}

@Preview
@Composable
private fun PreviewLong() {
    AppTheme { StatusText("Nothing was heard: the recording was silent, so no text was sent to the engine at all.") }
}
