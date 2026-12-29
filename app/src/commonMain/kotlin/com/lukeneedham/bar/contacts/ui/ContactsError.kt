package com.lukeneedham.bar.contacts.ui

/** Why the last thing done on the Contacts page failed, shown on the page until the next try. */
enum class ContactsError {
    /** The contacts permission was refused. */
    PermissionDenied,

    /** The contact's number has no country code. */
    NoCountryCode,

    /** Switching the app would make a second contact with the same number and app. */
    AlreadySaved,
}
