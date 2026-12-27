package com.lukeneedham.bar.screenshot

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lukeneedham.bar.contacts.ui.ContactItem
import com.lukeneedham.bar.contacts.ui.ContactsPageContent
import com.lukeneedham.bar.contacts.ui.ContactsUiState
import com.lukeneedham.bar.ui.theme.AppTheme
import com.lukeneedham.bar.voice.bike.ChatApp

/** Rendered by CI to docs/screenshots/<position in order.txt>-ContactsPage.png. */
@Preview
@Composable
private fun ContactsPageScreenshot() {
    val state = ContactsUiState(
        contacts = listOf(
            ContactItem("+447700900123", "Abdul Karim", ChatApp.Signal, null),
            ContactItem("+15551234567", "Sam Rivers", ChatApp.WhatsApp, null),
            ContactItem("+31612345678", "Judith Smith", ChatApp.Signal, null),
        ),
    )
    AppTheme { ContactsPageContent(state = state, onBack = {}, onAddContact = {}, onAppChange = { _, _ -> }, onChat = {}, onCall = {}, onRemove = {}) }
}
