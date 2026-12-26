package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.ui.theme.AppTheme

/** A small grey line of help under a title or a field. */
@Composable
internal fun HintText(text: String, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    BasicText(
        text = text,
        modifier = modifier,
        style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
    )
}

@Preview
@Composable
private fun Preview() {
    AppTheme { HintText("Each use case lists what can do it.") }
}

@Preview
@Composable
private fun PreviewLong() {
    AppTheme { HintText("A long help text that goes over several lines, so that the line height and the wrapping can be seen in the preview of the section.") }
}
