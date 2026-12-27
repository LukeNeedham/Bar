package com.lukeneedham.bar.contacts

/** What came of asking the user to pick a contact. */
sealed interface PickResult {
    /** The user picked [contact] (a new one, with the app Signal until they change it). */
    data class Picked(val contact: SavedContact) : PickResult

    /** The user left the picker without choosing, or the contact has no usable number. */
    data object Cancelled : PickResult

    /** The contacts permission was refused. */
    data object PermissionDenied : PickResult
}
