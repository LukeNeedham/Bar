package com.lukeneedham.bar.contacts.ui

data class ContactsUiState(
    val contacts: List<ContactItem> = emptyList(),
    /** Why the last try failed, or null. */
    val error: ContactsError? = null,
)
