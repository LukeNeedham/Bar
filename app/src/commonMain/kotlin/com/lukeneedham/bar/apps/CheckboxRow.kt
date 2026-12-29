package com.lukeneedham.bar.apps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.ui.theme.AppTheme

/** A labelled checkbox: the whole row toggles it. */
@Composable
internal fun CheckboxRow(label: String, isChecked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(value = isChecked, role = Role.Checkbox, onValueChange = onCheckedChange),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            CheckboxMark(isChecked)
        }
        BasicText(
            text = label,
            style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 16.sp, lineHeight = 22.sp),
        )
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { CheckboxRow(label = "Show in Bar", isChecked = true, onCheckedChange = {}) }
}

@Preview
@Composable
private fun PreviewUnchecked() {
    AppTheme { CheckboxRow(label = "Show in Bar", isChecked = false, onCheckedChange = {}) }
}
