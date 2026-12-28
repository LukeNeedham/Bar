package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.lukeneedham.bar.ui.theme.AppTheme

/**
 * A dialog that asks the user to confirm a destructive action (a delete, a remove). Only [onConfirm] does it: [onDismiss] (cancel, back, a tap
 * outside) leaves everything as it was. The caller closes the dialog in both.
 */
@Composable
internal fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    cancelText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        ConfirmDialogContent(
            title = title,
            message = message,
            confirmText = confirmText,
            cancelText = cancelText,
            onConfirm = onConfirm,
            onCancel = onDismiss,
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        ConfirmDialog(
            title = "Remove Abdul Karim?",
            message = "They are taken out of the contacts of Bar. The contact in your phone is not changed.",
            confirmText = "Remove",
            cancelText = "Cancel",
            onConfirm = {},
            onDismiss = {},
        )
    }
}
