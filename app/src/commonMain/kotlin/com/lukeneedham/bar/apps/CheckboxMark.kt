package com.lukeneedham.bar.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.ui.theme.AppTheme

/** The drawing of a checkbox, 24 dp: it does not react to touch, whatever holds it does. */
@Composable
internal fun CheckboxMark(isChecked: Boolean, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    Box(
        modifier = modifier
            .size(24.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (isChecked) theme.colors.accent.background else theme.colors.card.background)
            .border(2.dp, if (isChecked) theme.colors.accent.background else theme.colors.border, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (isChecked) {
            Box(modifier = Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(theme.colors.accent.text))
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { CheckboxMark(isChecked = true) }
}

@Preview
@Composable
private fun PreviewUnchecked() {
    AppTheme { CheckboxMark(isChecked = false) }
}
