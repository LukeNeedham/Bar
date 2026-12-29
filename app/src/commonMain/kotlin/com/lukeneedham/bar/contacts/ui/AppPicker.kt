package com.lukeneedham.bar.contacts.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.contacts_app_current
import com.lukeneedham.bar.generated.resources.contacts_app_in_use
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.bike.ChatApp
import com.lukeneedham.bar.voice.ui.components.AppButton
import org.jetbrains.compose.resources.stringResource

/**
 * The app of a contact: a button with the current app that, when pressed, opens a list of every app. An app that another contact already has
 * this number in ([takenApps]) is shown greyed out, says so, and cannot be picked.
 */
@Composable
internal fun AppPicker(
    current: ChatApp,
    takenApps: Set<ChatApp>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelect: (ChatApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        AppButton(text = current.displayName, onClick = { onExpandedChange(!expanded) })
        if (expanded) {
            ChatApp.entries.forEach { app ->
                AppOption(
                    app = app,
                    isCurrent = app == current,
                    isTaken = app in takenApps,
                    onClick = {
                        onExpandedChange(false)
                        if (app != current) onSelect(app)
                    },
                )
            }
        }
    }
}

@Composable
private fun AppOption(app: ChatApp, isCurrent: Boolean, isTaken: Boolean, onClick: () -> Unit) {
    val theme = AppTheme.current
    val enabled = !isTaken
    val note = when {
        isCurrent -> stringResource(Res.string.contacts_app_current)
        isTaken -> stringResource(Res.string.contacts_app_in_use)
        else -> null
    }
    Row(
        modifier = Modifier
            .sizeIn(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (enabled) theme.colors.accent.background else theme.colors.card.background)
            .then(if (enabled) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier.semantics { disabled() })
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            text = app.displayName,
            style = TextStyle(
                color = if (enabled) theme.colors.accent.text else theme.colors.border,
                fontFamily = theme.typefaces.body,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
            ),
        )
        if (note != null) {
            BasicText(
                text = note,
                style = TextStyle(color = if (enabled) theme.colors.accent.text else theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { AppPicker(ChatApp.Signal, emptySet(), expanded = false, onExpandedChange = {}, onSelect = {}, modifier = Modifier.padding(8.dp)) }
}

@Preview
@Composable
private fun PreviewOpen() {
    AppTheme { AppPicker(ChatApp.Signal, emptySet(), expanded = true, onExpandedChange = {}, onSelect = {}, modifier = Modifier.padding(8.dp)) }
}

@Preview
@Composable
private fun PreviewOpenWithTakenApp() {
    AppTheme { AppPicker(ChatApp.Signal, setOf(ChatApp.WhatsApp), expanded = true, onExpandedChange = {}, onSelect = {}, modifier = Modifier.padding(8.dp)) }
}
