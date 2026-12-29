package com.lukeneedham.bar.contacts.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.contacts_call
import com.lukeneedham.bar.generated.resources.contacts_chat
import com.lukeneedham.bar.generated.resources.contacts_remove
import com.lukeneedham.bar.generated.resources.ic_call
import com.lukeneedham.bar.generated.resources.ic_chat
import com.lukeneedham.bar.generated.resources.ic_delete
import com.lukeneedham.bar.ui.theme.AppTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** An icon-only button of a contact row, with its description for accessibility. */
@Composable
internal fun ContactIconButton(
    icon: DrawableResource,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = AppTheme.current
    Box(
        modifier = modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = description,
            modifier = Modifier.size(24.dp),
            colorFilter = ColorFilter.tint(theme.colors.card.text),
        )
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme { ContactIconButton(Res.drawable.ic_chat, stringResource(Res.string.contacts_chat), onClick = {}) }
}

@Preview
@Composable
private fun PreviewCall() {
    AppTheme { ContactIconButton(Res.drawable.ic_call, stringResource(Res.string.contacts_call), onClick = {}) }
}

@Preview
@Composable
private fun PreviewDelete() {
    AppTheme { ContactIconButton(Res.drawable.ic_delete, stringResource(Res.string.contacts_remove), onClick = {}) }
}
