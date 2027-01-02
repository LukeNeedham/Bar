package com.lukeneedham.bar.apps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.nicknames_cancel
import com.lukeneedham.bar.generated.resources.nicknames_new_label
import com.lukeneedham.bar.generated.resources.nicknames_save
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.ui.components.AppButton
import com.lukeneedham.bar.voice.ui.components.AppTextField
import org.jetbrains.compose.resources.stringResource

/** The field for a new nickname, with Save and Cancel under it. */
@Composable
internal fun NicknameAddRow(
    draft: String,
    onDraftChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    inputModifier: Modifier = Modifier,
    saveModifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppTextField(label = stringResource(Res.string.nicknames_new_label), value = draft, onValueChange = onDraftChange, inputModifier = inputModifier)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppButton(text = stringResource(Res.string.nicknames_save), onClick = onSave, modifier = saveModifier)
            AppButton(text = stringResource(Res.string.nicknames_cancel), onClick = onCancel)
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { NicknameAddRow(draft = "", onDraftChange = {}, onSave = {}, onCancel = {}) }
}

@Preview
@Composable
private fun PreviewTyped() {
    AppTheme { NicknameAddRow(draft = "directions", onDraftChange = {}, onSave = {}, onCancel = {}) }
}
