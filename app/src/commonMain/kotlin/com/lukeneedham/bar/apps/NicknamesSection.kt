package com.lukeneedham.bar.apps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.app_settings_nicknames_label
import com.lukeneedham.bar.generated.resources.nicknames_add
import com.lukeneedham.bar.generated.resources.nicknames_none
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

/** The nicknames of an app as a list, each with a delete button, and a plus button that opens the field for a new one. */
@Composable
internal fun NicknamesSection(
    nicknames: List<String>,
    isAdding: Boolean,
    draft: String,
    onAddStart: () -> Unit,
    onDraftChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier,
    addButtonModifier: Modifier = Modifier,
    inputModifier: Modifier = Modifier,
    saveModifier: Modifier = Modifier,
    nicknameModifier: (String) -> Modifier = { Modifier },
) {
    val theme = AppTheme.current
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText(
                text = stringResource(Res.string.app_settings_nicknames_label),
                modifier = Modifier.weight(1f),
                style = TextStyle(
                    color = theme.colors.text,
                    fontFamily = theme.typefaces.body,
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            if (!isAdding) IconButtonPlus(description = stringResource(Res.string.nicknames_add), onClick = onAddStart, modifier = addButtonModifier)
        }
        if (nicknames.isEmpty() && !isAdding) {
            BasicText(
                text = stringResource(Res.string.nicknames_none),
                style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
            )
        }
        nicknames.forEach { nickname ->
            NicknameRow(nickname = nickname, onDelete = { onDelete(nickname) }, modifier = nicknameModifier(nickname))
        }
        if (isAdding) {
            NicknameAddRow(draft = draft, onDraftChange = onDraftChange, onSave = onSave, onCancel = onCancel, inputModifier = inputModifier, saveModifier = saveModifier)
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        NicknamesSection(
            nicknames = listOf("nav", "directions"),
            isAdding = false,
            draft = "",
            onAddStart = {},
            onDraftChange = {},
            onSave = {},
            onCancel = {},
            onDelete = {},
        )
    }
}

@Preview
@Composable
private fun PreviewEmpty() {
    AppTheme {
        NicknamesSection(
            nicknames = emptyList(),
            isAdding = false,
            draft = "",
            onAddStart = {},
            onDraftChange = {},
            onSave = {},
            onCancel = {},
            onDelete = {},
        )
    }
}

@Preview
@Composable
private fun PreviewAdding() {
    AppTheme {
        NicknamesSection(
            nicknames = listOf("nav"),
            isAdding = true,
            draft = "directions",
            onAddStart = {},
            onDraftChange = {},
            onSave = {},
            onCancel = {},
            onDelete = {},
        )
    }
}
