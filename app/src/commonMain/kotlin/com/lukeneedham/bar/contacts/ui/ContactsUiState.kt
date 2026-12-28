package com.lukeneedham.bar.contacts.ui

data class ContactsUiState(
    val contacts: List<ContactItem> = emptyList(),
    /** The contacts permission was refused when the last contact was added. */
    val permissionDenied: Boolean = false,
)
