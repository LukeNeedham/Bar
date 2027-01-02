package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.ui.theme.AppTheme
import androidx.compose.ui.tooling.preview.Preview

/** A labelled text field. [minLines] above 1 makes it a multi-line field. */
@Composable
internal fun AppTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    minLines: Int = 1,
    focusRequester: FocusRequester? = null,
    /** Shows dots in place of the text: for a key. */
    isMasked: Boolean = false,
    /** For the input itself, where a test types. */
    inputModifier: Modifier = Modifier,
) {
    val theme = AppTheme.current
    // Keeps the cursor, which a plain String value would put at the start: it starts at the end of the text, where a person adds more.
    var field by remember { mutableStateOf(TextFieldValue(value, TextRange(value.length))) }
    if (field.text != value) field = TextFieldValue(value, TextRange(value.length))
    Column(modifier = modifier.fillMaxWidth()) {
        BasicText(
            text = label,
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        BasicTextField(
            value = field,
            onValueChange = {
                field = it
                if (it.text != value) onValueChange(it.text)
            },
            visualTransformation = if (isMasked) PasswordVisualTransformation() else VisualTransformation.None,
            minLines = minLines,
            singleLine = minLines == 1,
            textStyle = TextStyle(color = theme.colors.card.text, fontFamily = theme.typefaces.body, fontSize = 16.sp, lineHeight = 22.sp),
            cursorBrush = SolidColor(theme.colors.accent.background),
            modifier = inputModifier
                .padding(top = 4.dp)
                .fillMaxWidth()
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .clip(RoundedCornerShape(12.dp))
                .background(theme.colors.card.background)
                .padding(12.dp),
        )
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { AppTextField(label = "Model", value = "gpt-4o-mini", onValueChange = {}) }
}
