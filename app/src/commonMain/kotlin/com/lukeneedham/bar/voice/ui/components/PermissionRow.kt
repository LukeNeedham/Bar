package com.lukeneedham.bar.voice.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.permission_accessibility
import com.lukeneedham.bar.generated.resources.permission_battery
import com.lukeneedham.bar.generated.resources.permission_grant
import com.lukeneedham.bar.generated.resources.permission_granted
import com.lukeneedham.bar.generated.resources.permission_microphone
import com.lukeneedham.bar.generated.resources.permission_notification_access
import com.lukeneedham.bar.generated.resources.permission_overlay
import com.lukeneedham.bar.voice.permission.Permission
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** One permission: what it is for, and a button to grant it until it is granted. */
@Composable
internal fun PermissionRow(permission: Permission, isGranted: Boolean, onGrant: () -> Unit, modifier: Modifier = Modifier) {
    val theme = AppTheme.current
    val label = when (permission) {
        Permission.Microphone -> stringResource(Res.string.permission_microphone)
        Permission.NotificationAccess -> stringResource(Res.string.permission_notification_access)
        Permission.Accessibility -> stringResource(Res.string.permission_accessibility)
        Permission.Overlay -> stringResource(Res.string.permission_overlay)
        Permission.Battery -> stringResource(Res.string.permission_battery)
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            text = label,
            modifier = Modifier.weight(1f),
            style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 15.sp, lineHeight = 20.sp),
        )
        if (isGranted) {
            BasicText(
                text = stringResource(Res.string.permission_granted),
                style = TextStyle(color = theme.colors.accent.background, fontFamily = theme.typefaces.body, fontSize = 15.sp, lineHeight = 20.sp),
            )
        } else {
            AppButton(text = stringResource(Res.string.permission_grant), onClick = onGrant)
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { PermissionRow(permission = Permission.Overlay, isGranted = false, onGrant = {}) }
}
