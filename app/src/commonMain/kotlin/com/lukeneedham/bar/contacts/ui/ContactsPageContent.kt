package com.lukeneedham.bar.contacts.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bar.generated.resources.Res
import com.lukeneedham.bar.generated.resources.contacts_add
import com.lukeneedham.bar.generated.resources.contacts_back
import com.lukeneedham.bar.generated.resources.contacts_empty
import com.lukeneedham.bar.generated.resources.contacts_help
import com.lukeneedham.bar.generated.resources.contacts_error_already_saved
import com.lukeneedham.bar.generated.resources.contacts_error_no_country_code
import com.lukeneedham.bar.generated.resources.contacts_permission_denied
import com.lukeneedham.bar.generated.resources.contacts_remove
import com.lukeneedham.bar.generated.resources.contacts_remove_cancel
import com.lukeneedham.bar.generated.resources.contacts_remove_message
import com.lukeneedham.bar.generated.resources.contacts_remove_title
import com.lukeneedham.bar.generated.resources.contacts_title
import com.lukeneedham.bar.contacts.ContactKey
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.bike.ChatApp
import com.lukeneedham.bar.voice.ui.components.AppButton
import com.lukeneedham.bar.voice.ui.components.ConfirmDialog
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** All of the page's UI: the contacts that "message ..." opens a chat with, each with the photo from the phone, and a button that adds one. */
@Composable
internal fun ContactsPageContent(
    state: ContactsUiState,
    onBack: () -> Unit,
    onAddContact: () -> Unit,
    onAppChange: (key: ContactKey, app: ChatApp) -> Unit,
    onChat: (key: ContactKey) -> Unit,
    onCall: (key: ContactKey) -> Unit,
    onRemove: (key: ContactKey) -> Unit,
) {
    val theme = AppTheme.current
    var contactToRemove by remember { mutableStateOf<ContactItem?>(null) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.colors.background)
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BasicText(
            text = stringResource(Res.string.contacts_title),
            style = TextStyle(color = theme.colors.text, fontFamily = theme.typefaces.body, fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold),
        )
        BasicText(
            text = stringResource(Res.string.contacts_help),
            style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 13.sp, lineHeight = 18.sp),
        )
        if (state.error != null) {
            BasicText(
                text = stringResource(state.error.message()),
                style = TextStyle(color = theme.colors.status.failed, fontFamily = theme.typefaces.body, fontSize = 14.sp, lineHeight = 20.sp),
            )
        }
        if (state.contacts.isEmpty()) {
            BasicText(
                text = stringResource(Res.string.contacts_empty),
                style = TextStyle(color = theme.colors.border, fontFamily = theme.typefaces.body, fontSize = 14.sp, lineHeight = 20.sp),
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(state.contacts, key = { it.key.id }) { contact ->
                    ContactRow(
                        contact = contact,
                        onAppChange = { onAppChange(contact.key, it) },
                        onChat = { onChat(contact.key) },
                        onCall = { onCall(contact.key) },
                        onRemove = { contactToRemove = contact },
                    )
                }
            }
        }
        AppButton(text = stringResource(Res.string.contacts_add), onClick = onAddContact, modifier = Modifier.fillMaxWidth())
        AppButton(text = stringResource(Res.string.contacts_back), onClick = onBack, modifier = Modifier.fillMaxWidth())
    }
    contactToRemove?.let { contact ->
        ConfirmDialog(
            title = stringResource(Res.string.contacts_remove_title, contact.name),
            message = stringResource(Res.string.contacts_remove_message),
            confirmText = stringResource(Res.string.contacts_remove),
            cancelText = stringResource(Res.string.contacts_remove_cancel),
            onConfirm = {
                contactToRemove = null
                onRemove(contact.key)
            },
            onDismiss = { contactToRemove = null },
        )
    }
}

private fun ContactsError.message(): StringResource = when (this) {
    ContactsError.PermissionDenied -> Res.string.contacts_permission_denied
    ContactsError.NoCountryCode -> Res.string.contacts_error_no_country_code
    ContactsError.AlreadySaved -> Res.string.contacts_error_already_saved
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        ContactsPageContent(
            state = ContactsUiState(
                contacts = listOf(
                    ContactItem("+447700900123", "Abdul Karim", ChatApp.Signal, null),
                    ContactItem("+15551234567", "Sam", ChatApp.WhatsApp, null),
                ),
            ),
            onBack = {}, onAddContact = {}, onAppChange = { _, _ -> }, onChat = {}, onCall = {}, onRemove = {},
        )
    }
}

@Preview
@Composable
private fun PreviewEmpty() {
    AppTheme { ContactsPageContent(state = ContactsUiState(), onBack = {}, onAddContact = {}, onAppChange = { _, _ -> }, onChat = {}, onCall = {}, onRemove = {}) }
}

@Preview
@Composable
private fun PreviewPermissionDenied() {
    AppTheme {
        ContactsPageContent(state = ContactsUiState(error = ContactsError.PermissionDenied), onBack = {}, onAddContact = {}, onAppChange = { _, _ -> }, onChat = {}, onCall = {}, onRemove = {})
    }
}

@Preview
@Composable
private fun PreviewNoCountryCode() {
    AppTheme {
        ContactsPageContent(
            state = ContactsUiState(
                contacts = listOf(ContactItem("+447700900123", "Abdul Karim", ChatApp.Signal, null)),
                error = ContactsError.NoCountryCode,
            ),
            onBack = {}, onAddContact = {}, onAppChange = { _, _ -> }, onChat = {}, onCall = {}, onRemove = {},
        )
    }
}

@Preview
@Composable
private fun PreviewAlreadySaved() {
    AppTheme {
        ContactsPageContent(
            state = ContactsUiState(
                contacts = listOf(
                    ContactItem("+447700900123", "Abdul Signal", ChatApp.Signal, null),
                    ContactItem("+447700900123", "Abdul WhatsApp", ChatApp.WhatsApp, null),
                ),
                error = ContactsError.AlreadySaved,
            ),
            onBack = {}, onAddContact = {}, onAppChange = { _, _ -> }, onChat = {}, onCall = {}, onRemove = {},
        )
    }
}
