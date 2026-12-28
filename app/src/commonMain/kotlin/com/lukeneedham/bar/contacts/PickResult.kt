package com.lukeneedham.bar.contacts

/** What came of asking the user to pick a contact. */
sealed interface PickResult {
    /** The user picked [contact] (a new one, with the app Signal until they change it). */
    data class Picked(val contact: SavedContact) : PickResult

    /** The user left the picker without choosing, or the picker gave no number. */
    data object Cancelled : PickResult

    /** The contact has a phone number, but none with a country code (`+44...`), so the chat link cannot be made. */
    data object NoCountryCode : PickResult

    /** The contacts permission was refused. */
    data object PermissionDenied : PickResult
}
